import type { ApiError } from "../types/api";

// Le message ne s'affiche que si l'erreur concerne ce champ
export const messageDuChamp = (error: ApiError | null | undefined, field: string) =>
    error?.champ === field ? error.message : undefined;

// Attributs communs de l'élément de saisie (input ou select)
export const proprietesChamp = (field: string, message?: string) => ({
    id: field,
    name: field,
    "aria-invalid": message !== undefined,
    "aria-describedby": message ? `${field}-erreur` : undefined,
});

// Valeur du champ, avec une erreur précise si le nom n'existe pas dans le formulaire
export const valeurDuChamp = (champs: Record<string, string>, field: string) => {
    if (!(field in champs)) {
        throw new Error(`Le champ "${field}" n'existe pas dans le formulaire.`);
    }
    return champs[field];
};


// Intégration : erreur de saisie détectée à l'écran, au même format que celles de l'API
export const erreurChamp = (champ: string, message: string) =>
    ({ code: "FORMULAIRE_INVALIDE", message, champ }) satisfies ApiError;