import type { LoginRequest } from "./auth";

export type UtilisateurRequest = {
    infoConnexion: LoginRequest;
    infoPerso: {
        nom: string;
        prenom: string;
        telephone?: string;
    };
    idService?: string;
    idRole: string;
};

