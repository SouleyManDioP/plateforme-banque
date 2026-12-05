package org.banque.virementsservice.controller;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/virements")
public class VirementController {

    private final RestClient client;
    private final CircuitBreakerFactory<?, ?> cbFactory;
    private final AtomicLong seq = new AtomicLong(0);

    public VirementController(RestClient.Builder builder, CircuitBreakerFactory<?, ?> cbFactory) {
        this.client = builder.baseUrl("http://comptes-service").build();
        this.cbFactory = cbFactory;
    }

    // Consultation du solde, protégée par le disjoncteur
    @GetMapping("/solde/{numero}")
    public Map<String, Object> solde(@PathVariable String numero) {
        return cbFactory.create("comptes").run(
                () -> client.get().uri("/comptes/{n}/solde", numero)
                        .retrieve().body(new ParameterizedTypeReference<Map<String, Object>>() {}),
                ex -> Map.of("numeroCompte", numero,
                        "message", "Service des comptes indisponible, réessayez plus tard",
                        "repli", true));
    }

    // Virement : débit puis crédit
    @PostMapping
    public Map<String, Object> virement(@RequestBody Map<String, Object> body) {
        String src = (String) body.get("compteSource");
        String dst = (String) body.get("compteDestination");
        BigDecimal montant = new BigDecimal(body.get("montant").toString());
        Map<String, BigDecimal> payload = Map.of("montant", montant);

        try {
            client.post().uri("/comptes/{n}/debit", src).body(payload).retrieve().toBodilessEntity();
            try {
                client.post().uri("/comptes/{n}/credit", dst).body(payload).retrieve().toBodilessEntity();
            } catch (Exception e) {
                // compensation : on recrédite le compte source
                client.post().uri("/comptes/{n}/credit", src).body(payload).retrieve().toBodilessEntity();
                throw e;
            }
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), e.getResponseBodyAsString());
        }
        return Map.of("transferId", seq.incrementAndGet(), "statut", "EXECUTE");
    }
}