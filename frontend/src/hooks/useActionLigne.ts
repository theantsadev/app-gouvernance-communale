import { useState } from "react";
import type { ApiError } from "../types/api";

// Affichage : exécute une action sur une ligne d'un tableau (verrou du bouton, message d'erreur).
export const useActionLigne = () => {
    const [actionEnCours, setActionEnCours] = useState<string | null>(null);
    const [erreurAction, setErreurAction] = useState<string | null>(null);

    const executer = async (idLigne: string, action: () => Promise<void>) => {
        setActionEnCours(idLigne);
        setErreurAction(null);
        try {
            await action();
        } catch (cause) {
            setErreurAction((cause as ApiError).message);
        } finally {
            setActionEnCours(null);
        }
    };

    return { actionEnCours, erreurAction, executer };
};