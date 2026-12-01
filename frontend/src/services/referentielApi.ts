import type { OptionResponse } from "../types/referentiel";
import { apiFetch } from "./apiClient";

//Intégration : récupère les services actifs.
export async function listerServices(): Promise<OptionResponse[]> {
    return apiFetch<OptionResponse[]>("/api/socle/service");
}

//Intégration : récupère les FKT actifs.
export async function listerFkt(): Promise<OptionResponse[]> {
    return apiFetch<OptionResponse[]>("/api/socle/fkt");
}

//Intégration : récupère les canaux actifs.
export async function listerCanaux(): Promise<OptionResponse[]> {
    return apiFetch<OptionResponse[]>("/api/socle/canal");
}