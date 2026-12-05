package org.banque.comptesservice.controller;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.ConcurrentHashMap;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/comptes")


public class CompteController {

    private final Map<String, BigDecimal> comptes = new ConcurrentHashMap<>();

    @Value("${server.port}")
    private String port;

    @PostConstruct
    void init() {
        comptes.put("SN00000001", new BigDecimal("100000"));
        comptes.put("SN00000002", new BigDecimal("50000"));
    }

    @GetMapping("/{numero}/solde")
    public Map<String, Object> solde(@PathVariable String numero) {
        BigDecimal s = comptes.get(numero);
        if (s == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable : " + numero);
        return Map.of("numeroCompte", numero, "solde", s, "devise", "XOF", "instance", port);
    }

    @PostMapping("/{numero}/debit")
    public synchronized Map<String, Object> debit(@PathVariable String numero, @RequestBody Map<String, BigDecimal> body) {
        BigDecimal montant = body.get("montant");
        BigDecimal s = comptes.get(numero);
        if (s == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable : " + numero);
        if (montant == null || montant.signum() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Montant invalide");
        if (s.compareTo(montant) < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solde insuffisant");
        comptes.put(numero, s.subtract(montant));
        return Map.of("numeroCompte", numero, "solde", comptes.get(numero), "instance", port);
    }

    @PostMapping("/{numero}/credit")
    public synchronized Map<String, Object> credit(@PathVariable String numero, @RequestBody Map<String, BigDecimal> body) {
        BigDecimal montant = body.get("montant");
        BigDecimal s = comptes.get(numero);
        if (s == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable : " + numero);
        if (montant == null || montant.signum() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Montant invalide");
        comptes.put(numero, s.add(montant));
        return Map.of("numeroCompte", numero, "solde", comptes.get(numero), "instance", port);
    }
}