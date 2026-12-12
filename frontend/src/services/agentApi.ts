import type { AgentRequest, AgentResponse } from "../types/agent";
import { creerApiRessource } from "./resourceApi";

const agentsApi = creerApiRessource("/api/socle/agents");

//Intégration : récupère la liste des agents.
export async function listerAgents(): Promise<AgentResponse[]> {
    return agentsApi.fetch<AgentResponse[]>();
}

//Intégration : récupère une fiche agent.
export async function consulterAgent(idAgent: string): Promise<AgentResponse> {
    return agentsApi.fetch<AgentResponse>(idAgent);
}

//Intégration : crée une fiche agent.
export async function creerAgent(requete: AgentRequest): Promise<AgentResponse> {
    return agentsApi.fetch<AgentResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : modifie une fiche agent.
export async function modifierAgent(idAgent: string, requete: AgentRequest): Promise<AgentResponse> {
    return agentsApi.fetch<AgentResponse>(idAgent, {
        method: "PUT",
        body: JSON.stringify(requete),
    });
}

//Intégration : désactive un agent actif.
export async function desactiverAgent(idAgent: string): Promise<void> {
    return agentsApi.fetch<void>(`${idAgent}/desactivation`, {
        method: "PATCH",
    });
}

//Intégration : recherche multicritere d'un agent
export async function rechercherAgents(recherche: string): Promise<AgentResponse[]> {
    const parametres = new URLSearchParams({ recherche });
    return agentsApi.fetch<AgentResponse[]>(`?${parametres}`);
}
