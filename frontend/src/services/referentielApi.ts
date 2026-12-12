import type { OptionResponse } from "../types/referentiel";
import { creerApiRessource } from "./resourceApi";

const socleApi = creerApiRessource("/api/socle");

//Intégration : récupère les services actifs.
export async function listerServices(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("service");
}

//Intégration : récupère les FKT actifs.
export async function listerFkt(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("fkt");
}

//Intégration : récupère les canaux actifs.
export async function listerCanaux(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("canal");
}

//Intégration : récupère les types de signalement actifs d'un service.
export async function listerTypesSignalement(idService: string): Promise<OptionResponse[]> {
    const parametres = new URLSearchParams({ idService });
    return socleApi.fetch<OptionResponse[]>(`type-signalement?${parametres}`);
}

//Intégration : récupère les urgences actives.
export async function listerUrgences(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("urgence");
}

//Intégration : récupère les risques actifs.
export async function listerRisques(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("risque");
}