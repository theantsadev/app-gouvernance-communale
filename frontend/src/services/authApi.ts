import type { LoginResponse } from "../types/auth";
import { supprimerSession } from "./sessionStorage";
import type { UtilisateurResponse } from "../types/auth";
import { creerApiRessource } from "./resourceApi";

const authApi = creerApiRessource("/api/socle/auth");
const utilisateurApi = creerApiRessource("/api/socle/utilisateurs");

export type SessionValidResponse = {
    valide: boolean;
};

// Intégration : appelle l'API de connexion avec le client HTTP partagé.
export async function login(
    email: string,
    motDePasse: string,
): Promise<LoginResponse> {
    return authApi.fetch<LoginResponse>("login", {
        method: "POST",
        body: JSON.stringify({ email, motDePasse }),
    });
}

// Intégration : révoque la session courante puis la supprime du navigateur.
export async function logout(): Promise<void> {
    try {
        await authApi.fetch<void>("logout", { method: "POST" });
    } finally {
        supprimerSession();
    }
}

// Intégration : vérifie la session courante auprès du backend.
export async function sessionValide(): Promise<SessionValidResponse> {
    return authApi.fetch<SessionValidResponse>("session/valid", {
        method: "POST",
    });
}

// Intégration : récupère l'utilisateur associé à la session courante.
export async function utilisateurConnecte(): Promise<UtilisateurResponse> {
    return utilisateurApi.fetch<UtilisateurResponse>("current");
}
