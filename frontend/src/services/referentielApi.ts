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

//Intégration : récupère les types actifs de signalement, éventuellement par service.
export async function listerTypesSignalement(idService?: string): Promise<OptionResponse[]> {
    const parametres = new URLSearchParams();
    if (idService) parametres.set("idService", idService);
    const query = parametres.size > 0 ? `?${parametres}` : "";
    return socleApi.fetch<OptionResponse[]>(`type-signalement${query}`);
}

//Intégration : récupère les urgences actives.
export async function listerUrgences(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("urgence");
}

//Intégration : récupère les risques actifs.
export async function listerRisques(): Promise<OptionResponse[]> {
    return socleApi.fetch<OptionResponse[]>("risque");
}

// Intégration : récupère les statuts actifs d'un type d'objet.
export async function listerStatuts(typeObjet: string): Promise<OptionResponse[]> {
    const parametres = new URLSearchParams({ typeObjet });
    return socleApi.fetch<OptionResponse[]>(`statut?${parametres}`);
}