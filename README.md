# Plateforme Banque intégrée

Projet final d'Intégration de services (ESMT, Master 2 ISI).
Un agent IA passe par un serveur MCP, puis par une API Gateway, puis par
WSO2 Micro Integrator, qui appelle un service SOAP Spring Boot.

Schéma : voir [docs/architecture.md](docs/architecture.md)
Risques : voir [docs/analyse-risques.md](docs/analyse-risques.md)

## Composants

| Dossier | Rôle | Port | TP |
|---|---|---|---|
| soap-service | Service SOAP Banque (Spring Boot) | 8080 | TP1 |
| wso2-integration | Médiation SOAP vers REST (WSO2 MI) | 8290 | TP2 |
| eureka-server | Découverte de services | 8761 | TP3 |
| comptes-service | Microservice comptes (2 instances) | 8082 / 8083 | TP3 |
| clients-service | Microservice clients | 8081 | TP3 |
| virements-service | Microservice virements | [port] | TP3 |
| api-gateway | Spring Cloud Gateway | 8000 | TP3 |
| mcp-server | Serveur MCP (Python) | stdio | TP5 |

## Ordre de démarrage

1. soap-service
2. wso2-integration
3. eureka-server
4. comptes-service (8082), puis une 2e instance avec `PORT=8083`
5. clients-service
6. virements-service
7. api-gateway

Les données sont en mémoire : après chaque redémarrage, recréer les comptes
(POST sur `http://localhost:8290/banque/clients`) et le client
(POST sur `http://localhost:8081/clients`).

## Test rapide

`GET http://localhost:8000/banque/solde/SN00000001` doit renvoyer le solde.

## Serveur MCP

Dans `mcp-server`, installer les dépendances (`pip install -r requirements.txt`
dans le `.venv`), puis lancer VS Code avec `.vscode/mcp.json` :

- `BANQUE_API_URL` = `http://localhost:8000/banque`
- `CLIENTS_API_URL` = `http://localhost:8000`

Outils : `consulter_solde`, `ajouter_client`, `effectuer_virement`
(avec confirmation). Ressource : `banque://clients/{id}`.
Prompt : `analyse_de_compte`.

## Démonstration vidéo

[Voir la vidéo](https://drive.google.com/file/d/10qj-fNMmT1m73OijgjeOMqvkrouoKw_x/view?usp=sharing)