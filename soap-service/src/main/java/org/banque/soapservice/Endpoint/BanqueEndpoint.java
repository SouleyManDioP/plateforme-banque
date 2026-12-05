package org.banque.soapservice.Endpoint;
import org.banque.soapservice.gen.*;
import org.banque.soapservice.service.BanqueService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class BanqueEndpoint {
    private static final String NS = "http://esmt.sn/banque";
    private final BanqueService service;

    public BanqueEndpoint(BanqueService service) { this.service = service; }

    @PayloadRoot(namespace = NS, localPart = "addClientRequest")
    @ResponsePayload
    public AddClientResponse addClient(@RequestPayload AddClientRequest req) {
        var c = service.addClient(req.getSoldeInitial());
        AddClientResponse r = new AddClientResponse();
        r.setClientId(c.clientId());
        r.setNumeroCompte(c.numero());
        return r;
    }

    @PayloadRoot(namespace = NS, localPart = "getSoldeRequest")
    @ResponsePayload
    public GetSoldeResponse getSolde(@RequestPayload GetSoldeRequest req) {
        GetSoldeResponse r = new GetSoldeResponse();
        r.setNumeroCompte(req.getNumeroCompte());
        r.setSolde(service.getSolde(req.getNumeroCompte()));
        r.setDevise("XOF");
        return r;
    }

    @PayloadRoot(namespace = NS, localPart = "addTransferRequest")
    @ResponsePayload
    public AddTransferResponse addTransfer(@RequestPayload AddTransferRequest req) {
        long id = service.transfer(req.getCompteSource(), req.getCompteDestination(), req.getMontant());
        AddTransferResponse r = new AddTransferResponse();
        r.setTransferId(id);
        r.setStatut("EXECUTE");
        return r;
    }

    @PayloadRoot(namespace = NS, localPart = "addPaymentRequest")
    @ResponsePayload
    public AddPaymentResponse addPayment(@RequestPayload AddPaymentRequest req) {
        long id = service.pay(req.getNumeroCompte(), req.getMontant());
        AddPaymentResponse r = new AddPaymentResponse();
        r.setPaymentId(id);
        r.setStatut("EXECUTE");
        return r;
    }
}