import type { PersonneResponse, SignalementRequest, SignalementResponse } from "../types/signalement";
import { apiFetch } from "./apiClient";

export async function rechercherPersonnes(recherche: string): Promise<PersonneResponse[]> {
    const parametres = new URLSearchParams({ recherche });
    return apiFetch<PersonneResponse[]>(`/api/signalement/personnes?${parametres}`);
}

export async function creerSignalement(requete: SignalementRequest): Promise<SignalementResponse> {
    return apiFetch<SignalementResponse>("/api/signalement", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}
