// types/ordreMission.ts
import type { AgentResponse } from "./agent";

// À garder identique à MoyenTransport.java
export type MoyenTransport = "TERRE" | "VEHICULE";

export type OrdreMissionRequest = {
    idIntervention: string;
    destination: string;
    motif: string;
    moyenTransport: MoyenTransport;
    dateEmission: string;           // "2026-12-12" (champ date)
};

export type OrdreMissionResponse = {
    idOrdreMission: string;
    idIntervention: string;
    destination: string;
    motif: string;
    moyenTransport: MoyenTransport;
    dateEmission: string;
    idStatut: string;
    libelleStatut: string;
    idChefService: string;
    agents: AgentResponse[];        // ceux de l'intervention, affectés à la planification
};