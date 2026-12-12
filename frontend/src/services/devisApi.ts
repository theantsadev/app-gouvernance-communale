import type { DevisRequest, DevisResponse } from "../types/devis";
import { creerApiRessource } from "./resourceApi";

const devisApi = creerApiRessource("/api/devis");

// Intégration : établit un devis pour un signalement.
export async function creerDevis(requete: DevisRequest): Promise<DevisResponse> {
    return devisApi.fetch<DevisResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : récupère un devis.
export async function consulterDevis(idDevis: string): Promise<DevisResponse> {
    return devisApi.fetch<DevisResponse>(idDevis);
}

//Intégration : récupère les versions de devis d'un signalement.
export async function listerDevis(idSignalement: string): Promise<DevisResponse[]> {
    const parametres = new URLSearchParams({ idSignalement });
    return devisApi.fetch<DevisResponse[]>(`?${parametres}`);
}