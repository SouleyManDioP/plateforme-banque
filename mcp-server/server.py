import os
import httpx
from mcp.server.fastmcp import FastMCP

# API REST du TP2 (WSO2 MI). Plus tard : l'adresse de la gateway.
BASE_URL = os.getenv("BANQUE_API_URL", "http://localhost:8290/banque")
# Pour la ressource client (clients-service du TP3)
CLIENTS_URL = os.getenv("CLIENTS_API_URL", "http://localhost:8081")

mcp = FastMCP("banque")


def _appel(methode: str, url: str, **kwargs) -> dict:
    try:
        r = httpx.request(methode, url, timeout=10, **kwargs)
        r.raise_for_status()
        return r.json()
    except httpx.HTTPStatusError as e:
        return {"erreur": f"Erreur {e.response.status_code}", "detail": e.response.text}
    except Exception as e:
        return {"erreur": "API indisponible", "detail": str(e)}


@mcp.tool()
def consulter_solde(numero_compte: str) -> dict:
    """Consulte le solde d'un compte bancaire (ex : SN00000001)."""
    return _appel("GET", f"{BASE_URL}/solde/{numero_compte}")


@mcp.tool()
def ajouter_client(nom: str, prenom: str, email: str, telephone: str,
                   solde_initial: float = 0) -> dict:
    """Crée un client et son compte bancaire. Renvoie le numéro de compte."""
    return _appel("POST", f"{BASE_URL}/clients", json={
        "nom": nom, "prenom": prenom, "email": email,
        "telephone": telephone, "soldeInitial": solde_initial,
    })


@mcp.tool()
def effectuer_virement(compte_source: str, compte_destination: str,
                       montant: float, confirme: bool = False) -> dict:
    """Effectue un virement entre deux comptes.
    IMPORTANT : demande d'abord à l'utilisateur de confirmer explicitement
    (comptes et montant), puis rappelle cet outil avec confirme=true.
    Ne mets jamais confirme=true sans accord de l'utilisateur."""
    if not confirme:
        return {
            "statut": "CONFIRMATION_REQUISE",
            "message": f"Virement de {montant} XOF de {compte_source} vers "
                       f"{compte_destination}. Demande la confirmation à l'utilisateur.",
        }
    return _appel("POST", f"{BASE_URL}/virements", json={
        "compteSource": compte_source,
        "compteDestination": compte_destination,
        "montant": montant,
    })

    
@mcp.resource("banque://clients/{client_id}")
def client(client_id: str) -> dict:
    """Fiche d'un client."""
    return _appel("GET", f"{CLIENTS_URL}/clients/{client_id}")


@mcp.prompt()
def analyse_de_compte(numero_compte: str) -> str:
    """Analyse d'un compte bancaire."""
    return (
        f"Analyse le compte {numero_compte}. Consulte son solde avec l'outil "
        "consulter_solde, puis résume la situation en quelques phrases : "
        "niveau du solde, points d'attention, conseils simples. "
        "N'effectue aucun virement."
    )


if __name__ == "__main__":
    mcp.run()  # transport stdio par défaut