import type { AgentRequest, AgentResponse } from "../types/agent";
import { apiFetch } from "./apiClient";

//Intégration : récupère la liste des agents.
export async function listerAgents(): Promise<AgentResponse[]> {
    return apiFetch<AgentResponse[]>("/api/socle/agent");
}

//Intégration : récupère une fiche agent.
export async function consulterAgent(idAgent: string): Promise<AgentResponse> {
    return apiFetch<AgentResponse>(`/api/socle/agent/${idAgent}`);
}

//Intégration : crée une fiche agent.
export async function creerAgent(requete: AgentRequest): Promise<AgentResponse> {
    return apiFetch<AgentResponse>("/api/socle/agent", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : modifie une fiche agent.
export async function modifierAgent(idAgent: string, requete: AgentRequest): Promise<AgentResponse> {
    return apiFetch<AgentResponse>(`/api/socle/agent/${idAgent}`, {
        method: "PUT",
        body: JSON.stringify(requete),
    });
}

//Intégration : désactive un agent actif.
export async function desactiverAgent(idAgent: string): Promise<void> {
    return apiFetch<void>(`/api/socle/agent/${idAgent}/desactivation`, {
        method: "PATCH",
    });
}