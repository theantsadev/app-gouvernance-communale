// services/ordreMissionApi.ts
import type { OrdreMissionRequest, OrdreMissionResponse } from "../types/ordreMission";
import { apiFetch } from "./apiClient";

//Intégration : établit un ordre de mission pour une intervention.
export async function etablirOrdreMission(requete: OrdreMissionRequest): Promise<OrdreMissionResponse> {
    return apiFetch<OrdreMissionResponse>("/api/socle/ordres-mission", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : récupère un ordre de mission.
export async function consulterOrdreMission(idOrdreMission: string): Promise<OrdreMissionResponse> {
    return apiFetch<OrdreMissionResponse>(`/api/socle/ordres-mission/${idOrdreMission}`);
}

//Intégration : récupère les ordres de mission d'une intervention.
export async function listerOrdresMission(idIntervention: string): Promise<OrdreMissionResponse[]> {
    const parametres = new URLSearchParams({ idIntervention });
    return apiFetch<OrdreMissionResponse[]>(`/api/socle/ordres-mission?${parametres}`);
}