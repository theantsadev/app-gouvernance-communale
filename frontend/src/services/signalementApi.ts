import type { PersonneResponse, QualificationRequest, SignalementRequest, SignalementResponse } from "../types/signalement";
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

//Intégration : récupère un signalement.
export async function consulterSignalement(idSignalement: string): Promise<SignalementResponse> {
    return apiFetch<SignalementResponse>(`/api/signalement/signalement/${idSignalement}`);
}

//Intégration : qualifie (ou requalifie) un signalement.
export async function qualifierSignalement(idSignalement: string, requete: QualificationRequest): Promise<void> {
    return apiFetch<void>(`/api/signalement/signalement/${idSignalement}/qualification`, {
        method: "PUT",
        body: JSON.stringify(requete),
    });
}
