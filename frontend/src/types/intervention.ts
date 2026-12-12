import type { AgentResponse } from "./agent";

export type PlanificationRequest = {
    idObjet: string,
    typeObjet: string;
    datePrevue: string
    agentIds: string[];
};

export type PlanificationResponse = {
    idIntervention: string;
    datePrevue: string
    agents: AgentResponse[];
};


export type ClotureRequest = {
    rapport: string;
    coutReel: number;
    dateCloture: string;
};

export type ClotureResponse = {
    idIntervention: string;
    idStatut: string;
    libelleStatut: string;
    rapport: string;
    coutReel: number;
    dateCloture: string;
};

export type InterventionResponse = {
    idIntervention: string;
    typeObjet: string;
    idObjet: string;
    datePrevue: string;
    idStatut: string;
    libelleStatut: string;
    rapport: string | null;
    coutReel: number | null;
    dateCloture: string | null;
    agents: AgentResponse[];
};