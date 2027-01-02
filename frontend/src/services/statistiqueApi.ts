import type { StatistiquesSignalement, StatistiquesSignalementFiltres } from "../types/statistiques";
import { creerApiRessource } from "./resourceApi";

const statistiquesApi = creerApiRessource("/api/statistiques");

export async function consulterStatistiquesSignalements(
    filtres: StatistiquesSignalementFiltres,
): Promise<StatistiquesSignalement> {
    const parametres = new URLSearchParams();
    Object.entries(filtres).forEach(([cle, valeur]) => {
        if (valeur) parametres.set(cle, valeur);
    });
    const query = parametres.size > 0 ? `?${parametres}` : "";
    return statistiquesApi.fetch<StatistiquesSignalement>(`signalements${query}`);
}
