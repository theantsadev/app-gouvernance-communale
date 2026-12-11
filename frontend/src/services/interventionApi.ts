import type { PlanificationRequest, PlanificationResponse } from "../types/intervention";
import { apiFetch } from "./apiClient";

export async function creerPlanification(requete: PlanificationRequest): Promise<PlanificationResponse> {
    return apiFetch<PlanificationResponse>("/api/socle/interventions", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}