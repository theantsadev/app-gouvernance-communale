import type { ModeSaisie } from "./saisie";

export type TypeDecision = "DECISION_DEVIS_MAIRE" | "DECISION_DEVIS_FINANCE" | "DECISION_ORDRE_MISSION_MAIRE";
export type ResultatDecision = "FAVORABLE" | "DEFAVORABLE";

export type DecisionRequest = {
    idObjet: string;
    typeDecision: TypeDecision;
    resultat: ResultatDecision;
    motif: string | null;
    decideurNom: string;
    dateDecision: string;
    mode: ModeSaisie;
};

export type DecisionResponse = DecisionRequest & {
    idDecision: string;
    idEnregistrePar: string;
};

