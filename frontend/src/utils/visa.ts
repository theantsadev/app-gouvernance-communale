import type { TypeVisa } from "../types/visa";

// Affichage : une entrée par type de visa (TypeScript refuse de compiler s'il en manque une)
export const LIBELLES_VISA: Record<TypeVisa, string> = {
    VISA_MAIRE_ORDRE_MISSION: "Visa du maire sur un ordre de mission",
    VISA_FKT: "Visa du FKT sur un signalement",
    VISA_FKT_DESCENTE: "Visa du FKT sur une descente",
};