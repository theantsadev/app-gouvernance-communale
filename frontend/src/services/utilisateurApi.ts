import type { UtilisateurResponse } from "../types/auth";
import type { UtilisateurRequest } from "../types/utilisateur";
import { apiFetch } from "./apiClient";


//Intégration : crée un nouvel utilisateur dans le backend.
export async function creerUtilisateur(requete: UtilisateurRequest): Promise<UtilisateurResponse> {
    return apiFetch<UtilisateurResponse>("/api/socle/utilisateurs", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}
