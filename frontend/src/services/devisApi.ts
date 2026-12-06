import type { DevisRequest, DevisResponse } from "../types/devis";
import { apiFetch } from "./apiClient";

// Intégration : établit un devis pour un signalement.
export async function creerDevis(requete: DevisRequest): Promise<DevisResponse> {
    return apiFetch<DevisResponse>("/api/signalement/devis", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : récupère un devis.
export async function consulterDevis(idDevis: string): Promise<DevisResponse> {
    return apiFetch<DevisResponse>(`/api/signalement/devis/${idDevis}`);
}

//Intégration : récupère les versions de devis d'un signalement.
export async function listerDevis(idSignalement: string): Promise<DevisResponse[]> {
    const parametres = new URLSearchParams({ idSignalement });
    return apiFetch<DevisResponse[]>(`/api/signalement/devis?${parametres}`);
}