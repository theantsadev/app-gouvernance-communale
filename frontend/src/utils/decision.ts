import type { TypeDecision } from "../types/decision";

// Affichage : une entrée par type de décision (TypeScript refuse de compiler s'il en manque une)
export const LIBELLES_DECISION: Record<TypeDecision, string> = {
    DECISION_DEVIS_MAIRE: "Décision du maire",
    DECISION_DEVIS_FINANCE: "Décision de la Finance",
    DECISION_ORDRE_MISSION_MAIRE: "Décision du maire",
};