import type { LoginRequest } from "./auth";

export type UtilisateurRequest = {
    login: LoginRequest;
    infoPersonnelle: {
        nom: string;
        prenom: string;
        telephone?: string;
    };
    idService?: string;
    idRole: string;
};

export type UtilisateurListeResponse = {
    idUtilisateur: string;
    email: string;
    nom: string;
    prenom: string;
    telephone: string | null;
    idRole: string;
    idService: string | null;
    actif: boolean;
};

export type MotDePasseTemporaireResponse = {
    motDePasseTemporaire: string;
};