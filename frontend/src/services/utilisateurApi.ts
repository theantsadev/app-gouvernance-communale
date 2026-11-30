import type { UtilisateurResponse } from "../types/auth";
import type { MotDePasseTemporaireResponse, UtilisateurListeResponse, UtilisateurRequest } from "../types/utilisateur";
import { apiFetch } from "./apiClient";


//Intégration : crée un nouvel utilisateur dans le backend.
export async function creerUtilisateur(requete: UtilisateurRequest): Promise<UtilisateurResponse> {
    return apiFetch<UtilisateurResponse>("/api/socle/utilisateur", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}


//Intégration : récupère la liste des comptes.
export async function listerUtilisateurs(): Promise<UtilisateurListeResponse[]> {
    return apiFetch<UtilisateurListeResponse[]>("/api/socle/utilisateur");
}

//Intégration : désactive un compte actif.
export async function desactiverUtilisateur(idUtilisateur: string): Promise<void> {
    return apiFetch<void>(`/api/socle/utilisateur/${idUtilisateur}/desactivation`, {
        method: "PATCH",
    });
}

//Intégration : réinitialise le mot de passe et retourne le mot de passe temporaire.
export async function reinitialiserMotDePasse(idUtilisateur: string): Promise<MotDePasseTemporaireResponse> {
    return apiFetch<MotDePasseTemporaireResponse>(
        `/api/socle/utilisateur/${idUtilisateur}/reinitialisation-mot-de-passe`,
        { method: "POST" },
    );
}