import type { VisaRequest, VisaResponse } from "../types/visa";
import { creerApiRessource } from "./resourceApi";

const visaApi = creerApiRessource("/api/socle/visas");

//Intégration : enregistre un visa, avec le scan en mode papier.
export async function enregistrerVisa(requete: VisaRequest, fichier: File | null): Promise<VisaResponse> {
    const donnees = new FormData();
    donnees.append("typeVisa", requete.typeVisa);
    donnees.append("idObjet", requete.idObjet);
    donnees.append("signataireNom", requete.signataireNom);
    if (requete.signataireFonction) donnees.append("signataireFonction", requete.signataireFonction);
    donnees.append("dateVisa", requete.dateVisa);
    donnees.append("mode", requete.mode);
    if (fichier) donnees.append("fichier", fichier);
    return visaApi.fetch<VisaResponse>("", { method: "POST", body: donnees });
}

//Intégration : récupère les visas d'un objet.
export async function listerVisas(typeObjet: string, idObjet: string): Promise<VisaResponse[]> {
    const parametres = new URLSearchParams({ typeObjet, idObjet });
    return visaApi.fetch<VisaResponse[]>(`?${parametres}`);
}