import type { ClotureRequest, ClotureResponse, PlanificationRequest, PlanificationResponse } from "../types/intervention";
import { apiFetch } from "./apiClient";

export async function creerPlanification(requete: PlanificationRequest): Promise<PlanificationResponse> {
    return apiFetch<PlanificationResponse>("/api/socle/interventions", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}



//Intégration : clôture une intervention avec son rapport et son coût réel.
export async function cloturerIntervention(idIntervention: string, requete: ClotureRequest): Promise<ClotureResponse> {
    return apiFetch<ClotureResponse>(`/api/socle/interventions/${idIntervention}/cloture`, {
        method: "POST",
        body: JSON.stringify(requete),
    });
}