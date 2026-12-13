import type { PointGeographique } from "./point";
import type { AgentResponse } from "./agent";

export type DescenteRequest = {
    idOrdreMission: string;
    localite: string;
    dateDescente: string;
    heureArrivee: string | null;
    heureDepart: string | null;
    observations: string | null;
    idAgents: string[];
    point: PointGeographique | null;
};

export type DescenteResponse = {
    idDescente: string;
    type: string;
    localite: string;
    dateDescente: string;
    heureArrivee: string | null;
    heureDepart: string | null;
    observations: string | null;
    idOrdreMission: string;
    idIntervention: string;
    agents: AgentResponse[];
    point: PointGeographique | null;
};
