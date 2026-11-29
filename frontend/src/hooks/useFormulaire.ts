import { useState } from "react";
import type { FormEvent } from "react";
import type { ApiError } from "../types/api";
import type { Formulaire } from "../types/formulaire";

export const useFormulaire = <T extends Record<string, string>>(
    valeursInitiales: T,
    envoyer: (saisie: T) => Promise<void>,
): Formulaire<T> => {
    const [champs, setChamps] = useState<T>(valeursInitiales);
    const [erreur, setErreur] = useState<ApiError | null>(null);
    const [envoiEnCours, setEnvoiEnCours] = useState(false);

    // Affichage : conserve les valeurs saisies
    const modifierChamp = (nom: keyof T & string, valeur: string) => {
        setChamps((actuels) => ({ ...actuels, [nom]: valeur }));
        setErreur(null);
    };

    // Intégration : exécute l'envoi ; l'erreur de l'API est gardée dans l'état
    const soumettre = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        setErreur(null);
        setEnvoiEnCours(true);
        try {
            await envoyer(champs);
        } catch (cause) {
            setErreur(cause as ApiError);
        } finally {
            setEnvoiEnCours(false);
        }
    };

    const formulaire = { champs, erreur, envoiEnCours, modifierChamp, soumettre };

    return formulaire;
};