import type { UtilisateurResponse } from "../types/auth";
import type { MotDePasseTemporaireResponse, UtilisateurListeResponse, UtilisateurRequest } from "../types/utilisateur";
import { creerApiRessource } from "./resourceApi";

const utilisateurApi = creerApiRessource("/api/socle/utilisateurs");

//Intégration : crée un nouvel utilisateur dans le backend.
export async function creerUtilisateur(requete: UtilisateurRequest): Promise<UtilisateurResponse> {
    return utilisateurApi.fetch<UtilisateurResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}


//Intégration : récupère la liste des comptes.
export async function listerUtilisateurs(): Promise<UtilisateurListeResponse[]> {
    return utilisateurApi.fetch<UtilisateurListeResponse[]>();
}

//Intégration : désactive un compte actif.
export async function desactiverUtilisateur(idUtilisateur: string): Promise<void> {
    return utilisateurApi.fetch<void>(`${idUtilisateur}/desactivation`, {
        method: "PATCH",
    });
}

//Intégration : réinitialise le mot de passe et retourne le mot de passe temporaire.
export async function reinitialiserMotDePasse(idUtilisateur: string): Promise<MotDePasseTemporaireResponse> {
    return utilisateurApi.fetch<MotDePasseTemporaireResponse>(
        `${idUtilisateur}/reinitialisation-mot-de-passe`,
        { method: "POST" },
    );
}