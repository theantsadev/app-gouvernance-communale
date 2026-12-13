import type { DescenteRequest, DescenteResponse } from "../types/descente";
import { apiFetch } from "./apiClient";
import { creerApiRessource } from "./resourceApi";

const descentesApi = creerApiRessource("/api/socle/descentes");

// Intégration : crée une descente de mission.
export async function creerDescente(requete: DescenteRequest): Promise<DescenteResponse> {
    return descentesApi.fetch<DescenteResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

// Intégration : récupère une descente.
export async function consulterDescente(idDescente: string): Promise<DescenteResponse> {
    return descentesApi.fetch<DescenteResponse>(idDescente);
}

// Intégration : liste les descentes d'un ordre de mission.
export async function listerDescentes(idOrdreMission: string): Promise<DescenteResponse[]> {
    const parametres = new URLSearchParams({ idOrdreMission });
    return apiFetch<DescenteResponse[]>(`/api/socle/descentes?${parametres}`);
}
