import type { ModeSaisie } from "./saisie";

// À garder identique à l'énumération TypeVisa du back
export type TypeVisa = "VISA_FKT" | "VISA_FKT_DESCENTE" | "VISA_MAIRE_ORDRE_MISSION";

export type VisaRequest = {
    typeVisa: TypeVisa;
    idObjet: string;
    signataireNom: string;
    signataireFonction: string | null;
    dateVisa: string;               // "2026-12-05T10:30" (champ datetime-local)
    mode: ModeSaisie;
};

export type VisaResponse = {
    idVisa: string;
    typeVisa: TypeVisa;
    typeObjet: string;
    idObjet: string;
    signataireNom: string;
    signataireFonction: string | null;
    dateVisa: string;
    mode: ModeSaisie;
    idEnregistrePar: string;
};