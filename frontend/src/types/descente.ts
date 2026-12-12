import type { PointGeographique } from "./point";

export type DescenteRequest = {
    type: string;
    localite: string;
    dateDescente: string;
    heureArrivee: string | null;
    heureDepart: string | null;
    observations: string | null;
    point: PointGeographique | null;
    idOrdreMission: string | null;
    idAgents: string[];
};

export type DescenteResponse = DescenteRequest & {
    idDescente: string;
};

export type OrdreMissionDescenteResponse = {
    idOrdreMission: string;
    destination: string;
};
