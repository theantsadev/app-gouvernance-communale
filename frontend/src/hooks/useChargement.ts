import { useEffect, useState } from "react";
import type { DependencyList } from "react";
import type { ApiError } from "../types/api";

export const useChargement = <T>(charger: () => Promise<T>, etatInitial: T, dependances: DependencyList = []) => {
    const [donnees, setDonnees] = useState<T>(etatInitial);
    const [chargement, setChargement] = useState(true);
    const [erreur, setErreur] = useState<ApiError | null>(null);
    const [version, setVersion] = useState(0);          // augmente à chaque recharger()

    // Intégration : lance le chargement au premier affichage, puis quand une dépendance change
    useEffect(() => {
        let annule = false;                              // ignore une réponse devenue obsolète

        const lancerChargement = async () => {
            setChargement(true);
            setErreur(null);
            try {
                const resultat = await charger();
                if (!annule) setDonnees(resultat);
            } catch (cause) {
                if (!annule) setErreur(cause as ApiError);
            } finally {
                if (!annule) setChargement(false);
            }
        };

        void lancerChargement();
        return () => { annule = true; };
        // `charger` est volontairement absent : c'est `dependances` qui décide quand recharger
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [...dependances, version]);

    const recharger = () => setVersion((valeur) => valeur + 1);

    return { donnees, chargement, erreur, recharger };
};