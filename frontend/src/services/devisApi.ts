import type { DevisRequest, DevisResponse } from "../types/devis";
import { apiFetch } from "./apiClient";

// Intégration : établit un devis pour un signalement.
export async function creerDevis(requete: DevisRequest): Promise<DevisResponse> {
    return apiFetch<DevisResponse>("/api/signalement/devis", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}