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

