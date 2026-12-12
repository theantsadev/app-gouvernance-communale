import type { DescenteRequest, DescenteResponse, OrdreMissionDescenteResponse } from "../types/descente";
import { creerApiRessource } from "./resourceApi";

const descentesApi = creerApiRessource("/api/descentes");

// Intégration : enregistre une descente.
export async function enregistrerDescente(requete: DescenteRequest): Promise<DescenteResponse> {
    return descentesApi.fetch<DescenteResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

// Intégration : récupère les ordres de mission visés.
export async function listerOrdresMissionVises(): Promise<OrdreMissionDescenteResponse[]> {
    return descentesApi.fetch<OrdreMissionDescenteResponse[]>("ordres-mission-vises");
}
