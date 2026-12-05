# Tests de l'API REST /banque (WSO2 MI)

Prérequis : service SOAP (TP1) sur le port 8080 et WSO2 MI démarré (port 8290).

## POST /banque/clients
```powershell
curl.exe -X POST http://localhost:8290/banque/clients -H "Content-Type: application/json" -d '{\"nom\":\"Diop\",\"prenom\":\"Souleyman\",\"email\":\"s@test.sn\",\"telephone\":\"770000000\",\"soldeInitial\":100000}'
```
Réponse : `{"clientId":3,"numeroCompte":"SN00000003"}`

## POST /banque/virements
```powershell
curl.exe -X POST http://localhost:8290/banque/virements -H "Content-Type: application/json" -d '{\"compteSource\":\"SN00000001\",\"compteDestination\":\"SN00000002\",\"montant\":5000}'
```
Réponse : `{"transferId":1,"statut":"EXECUTE"}`

## GET /banque/solde/{numeroCompte}
```powershell
curl.exe http://localhost:8290/banque/solde/SN00000001
curl.exe http://localhost:8290/banque/solde/SN00000002
```
Réponses après le virement :
- `{"numeroCompte":"SN00000001","solde":95000,"devise":"XOF"}`
- `{"numeroCompte":"SN00000002","solde":105000,"devise":"XOF"}`