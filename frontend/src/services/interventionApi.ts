import type { ClotureRequest, ClotureResponse, PlanificationRequest, PlanificationResponse } from "../types/intervention";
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