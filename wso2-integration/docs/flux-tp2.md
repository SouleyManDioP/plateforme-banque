# Flux du TP2 : exposition REST du service SOAP

```mermaid
sequenceDiagram
    participant C as Client (JSON)
    participant MI as WSO2 MI (API /banque)
    participant S as Service SOAP (Spring, port 8080)

    C->>MI: POST /banque/virements (JSON)
    MI->>MI: PayloadFactory : JSON vers SOAP
    MI->>S: Call : addTransferRequest (XML)
    S-->>MI: addTransferResponse (XML)
    MI->>MI: PayloadFactory : XML vers JSON
    MI-->>C: {"transferId":1,"statut":"EXECUTE"}
```

## Vue d'ensemble des ressources

```mermaid
flowchart LR
    C[Client JSON] --> API[API REST /banque<br/>WSO2 MI]
    API -->|GET /solde/numeroCompte| T1[PayloadFactory<br/>JSON vers SOAP]
    API -->|POST /clients| T1
    API -->|POST /virements| T1
    T1 --> CALL[Call<br/>BanqueSoapEP]
    CALL --> SOAP[Service SOAP<br/>Spring Boot :8080]
    SOAP --> T2[PayloadFactory<br/>SOAP vers JSON]
    T2 --> R[Respond JSON]
    R --> C
```

## Correspondance des ressources

| Méthode | URL REST | Opération SOAP |
|---|---|---|
| GET | /banque/solde/{numeroCompte} | getSoldeRequest |
| POST | /banque/clients | addClientRequest |
| POST | /banque/virements | addTransferRequest |

Patterns EIP : **Content Translator** (transformation JSON ↔ XML) et **Message Endpoint** (appel du service SOAP).