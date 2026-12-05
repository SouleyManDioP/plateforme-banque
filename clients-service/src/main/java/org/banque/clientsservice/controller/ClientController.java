package org.banque.clientsservice.controller;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final Map<Long, Map<String, Object>> clients = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    @PostMapping
    public Map<String, Object> creer(@RequestBody Map<String, Object> body) {
        long id = seq.incrementAndGet();
        Map<String, Object> client = new HashMap<>(body);
        client.put("id", id);
        clients.put(id, client);
        return client;
    }

    @GetMapping("/{id}")
    public Map<String, Object> lire(@PathVariable Long id) {
        Map<String, Object> c = clients.get(id);
        if (c == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable : " + id);
        return c;
    }

    @GetMapping
    public Collection<Map<String, Object>> lister() {
        return clients.values();
    }
}