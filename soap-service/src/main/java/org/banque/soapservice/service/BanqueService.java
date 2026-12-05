package org.banque.soapservice.service;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.banque.soapservice.execption.BanqueException;
@Service
public class BanqueService {

    public record Compte(String numero, long clientId, BigDecimal solde) {}

    private final Map<String, Compte> comptes = new ConcurrentHashMap<>();
    private final AtomicLong clientSeq = new AtomicLong(0);
    private final AtomicLong opSeq = new AtomicLong(0);

    public synchronized Compte addClient(BigDecimal soldeInitial) {
        long id = clientSeq.incrementAndGet();
        String numero = "SN" + String.format("%08d", id);
        BigDecimal s = soldeInitial == null ? BigDecimal.ZERO : soldeInitial;
        if (s.signum() < 0) throw new BanqueException("Solde initial négatif");
        Compte c = new Compte(numero, id, s);
        comptes.put(numero, c);
        return c;
    }

    public Compte getCompte(String numero) {
        Compte c = comptes.get(numero);
        if (c == null) throw new BanqueException("Compte introuvable : " + numero);
        return c;
    }

    public BigDecimal getSolde(String numero) {
        return getCompte(numero).solde();
    }

    public synchronized long transfer(String src, String dst, BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) throw new BanqueException("Montant invalide");
        if (src.equals(dst)) throw new BanqueException("Comptes identiques");
        Compte a = getCompte(src), b = getCompte(dst);
        if (a.solde().compareTo(montant) < 0) throw new BanqueException("Solde insuffisant");
        comptes.put(src, new Compte(src, a.clientId(), a.solde().subtract(montant)));
        comptes.put(dst, new Compte(dst, b.clientId(), b.solde().add(montant)));
        return opSeq.incrementAndGet();
    }

    public synchronized long pay(String numero, BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) throw new BanqueException("Montant invalide");
        Compte a = getCompte(numero);
        if (a.solde().compareTo(montant) < 0) throw new BanqueException("Solde insuffisant");
        comptes.put(numero, new Compte(numero, a.clientId(), a.solde().subtract(montant)));
        return opSeq.incrementAndGet();
    }
}