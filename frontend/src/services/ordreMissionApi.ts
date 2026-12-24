// services/ordreMissionApi.ts
import type { OrdreMissionRequest, OrdreMissionResponse } from "../types/ordreMission";
import { creerApiRessource } from "./resourceApi";

const ordreMissionApi = creerApiRessource("/api/socle/ordres-mission");

//Intégration : établit un ordre de mission pour une intervention.
export async function etablirOrdreMission(requete: OrdreMissionRequest): Promise<OrdreMissionResponse> {
    return ordreMissionApi.fetch<OrdreMissionResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : récupère un ordre de mission.
export async function consulterOrdreMission(idOrdreMission: string): Promise<OrdreMissionResponse> {
    return ordreMissionApi.fetch<OrdreMissionResponse>(idOrdreMission);
}

//Intégration : récupère les ordres de mission d'une intervention.
export async function listerOrdresMission(idIntervention: string): Promise<OrdreMissionResponse[]> {
    const parametres = new URLSearchParams({ idIntervention });
    return ordreMissionApi.fetch<OrdreMissionResponse[]>(`?${parametres}`);
}