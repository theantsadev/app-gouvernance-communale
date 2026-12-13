import type { ClotureRequest, ClotureResponse, InterventionResponse, PlanificationRequest, PlanificationResponse } from "../types/intervention";
import { apiFetch } from "./apiClient";
import { creerApiRessource } from "./resourceApi";

const interventionsApi = creerApiRessource("/api/socle/interventions");

export async function creerPlanification(requete: PlanificationRequest): Promise<PlanificationResponse> {
    return interventionsApi.fetch<PlanificationResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}



//Intégration : clôture une intervention avec son rapport et son coût réel.
export async function cloturerIntervention(idIntervention: string, requete: ClotureRequest): Promise<ClotureResponse> {
    return interventionsApi.fetch<ClotureResponse>(`${idIntervention}/cloture`, {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : récupère une intervention.
export async function consulterIntervention(idIntervention: string): Promise<InterventionResponse> {
    return apiFetch<InterventionResponse>(`/api/socle/interventions/${idIntervention}`);
}

// Intégration : récupère les interventions liées à un objet.
export async function listerInterventions(typeObjet: string, idObjet: string): Promise<InterventionResponse[]> {
    const parametres = new URLSearchParams({ typeObjet, idObjet });
    return apiFetch<InterventionResponse[]>(`/api/socle/interventions?${parametres}`);
}