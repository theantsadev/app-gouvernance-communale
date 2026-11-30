// hooks/useOptions.ts
import { champsDe } from "../utils/entiteMeta";
import type { EntiteMeta } from "../types/entiteMeta";
import type { OptionSelect } from "../types/formulaire";
import { useChargement } from "./useChargement";

// Charge en parallèle la source de chaque select. `meta` doit être une constante du module.
export const useOptions = <T extends Record<string, string>>(meta: EntiteMeta<T>) => {
    const { donnees, chargement, erreur } = useChargement(async () => {
        const sources = champsDe(meta).flatMap(([field, champ]) =>
            champ.source ? [[field, champ.source] as const] : []);
        const entrees = await Promise.all(
            sources.map(async ([field, source]) => [field, await source()] as const));
        return Object.fromEntries(entrees) as Record<string, OptionSelect[]>;
    }, null);

    return { options: donnees ?? {}, chargement, erreur };
};