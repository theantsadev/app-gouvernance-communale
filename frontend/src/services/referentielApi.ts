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

//Intégration : récupère les types de signalement actifs d'un service.
export async function listerTypesSignalement(idService: string): Promise<OptionResponse[]> {
    const parametres = new URLSearchParams({ idService });
    return apiFetch<OptionResponse[]>(`/api/socle/type-signalement?${parametres}`);
}

//Intégration : récupère les urgences actives.
export async function listerUrgences(): Promise<OptionResponse[]> {
    return apiFetch<OptionResponse[]>("/api/socle/urgence");
}

//Intégration : récupère les risques actifs.
export async function listerRisques(): Promise<OptionResponse[]> {
    return apiFetch<OptionResponse[]>("/api/socle/risque");
}