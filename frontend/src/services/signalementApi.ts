import type {
    PersonneResponse,
    QualificationRequest,
    SignalementFiltres,
    SignalementRequest,
    SignalementResponse,
    SignalementSuiviResponse,
} from "../types/signalement";
import { creerApiRessource } from "./resourceApi";

const signalementApi = creerApiRessource("/api/signalements");

export async function rechercherPersonnes(recherche: string): Promise<PersonneResponse[]> {
    const parametres = new URLSearchParams({ recherche });
    return signalementApi.fetch<PersonneResponse[]>(`personnes?${parametres}`);
}

export async function rechercherSignalements(filtres: SignalementFiltres = {}): Promise<SignalementResponse[]> {
    const parametres = new URLSearchParams();
    Object.entries(filtres).forEach(([cle, valeur]) => {
        if (valeur) parametres.set(cle, valeur);
    });
    const query = parametres.size > 0 ? `?${parametres}` : "";
    return signalementApi.fetch<SignalementResponse[]>(query);
}

export async function creerSignalement(requete: SignalementRequest): Promise<SignalementResponse> {
    return signalementApi.fetch<SignalementResponse>("", {
        method: "POST",
        body: JSON.stringify(requete),
    });
}

//Intégration : récupère un signalement.
export async function consulterSignalement(idSignalement: string): Promise<SignalementResponse> {
    return signalementApi.fetch<SignalementResponse>(idSignalement);
}

// Intégration : récupère l'historique d'un signalement.
export async function listerSuiviSignalement(idSignalement: string): Promise<SignalementSuiviResponse[]> {
    return signalementApi.fetch<SignalementSuiviResponse[]>(`${idSignalement}/suivi`);
}

//Intégration : qualifie (ou requalifie) un signalement.
export async function qualifierSignalement(idSignalement: string, requete: QualificationRequest): Promise<void> {
    return signalementApi.fetch<void>(`${idSignalement}/qualification`, {
        method: "PUT",
        body: JSON.stringify(requete),
    });
}
