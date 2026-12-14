import { createContext, useContext } from "react";
import type { ApiError } from "../../../types/api";

export type FormulaireContexte = {
    champs: Record<string, string>;
    erreur: ApiError | null;
    modifierChamp: (field: string, value: string) => void;
};

export const FormContext = createContext<FormulaireContexte | null>(null);

export const useFormContext = () => {
    const contexte = useContext(FormContext);
    if (!contexte) {
        throw new Error("Input et Select doivent être utilisés à l'intérieur d'un composant Form.");
    }
    return contexte;
};