```mermaid
flowchart LR
  A[Agent IA<br/>VS Code Copilot] --> M[Serveur MCP<br/>Python]
  M --> G[API Gateway :8000]
  G --> I[WSO2 MI :8290]
  I --> S[Service SOAP :8080]
  G --> MS[Microservices Spring<br/>comptes, clients, virements]
  MS -.-> E[Eureka :8761]
  G -.-> N[n8n<br/>notification client]
```