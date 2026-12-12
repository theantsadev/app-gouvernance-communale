import type { DecisionRequest, DecisionResponse } from "../types/decision";
import { creerApiRessource } from "./resourceApi";

const decisionsApi = creerApiRessource("/api/socle/decisions");

// Intégration : enregistre une décision.
//Intégration : enregistre une décision, avec le scan en mode papier.
export async function enregistrerDecision(requete: DecisionRequest, fichier: File | null): Promise<DecisionResponse> {
    const donnees = new FormData();
    donnees.append("typeDecision", requete.typeDecision);
    donnees.append("idObjet", requete.idObjet);
    donnees.append("resultat", requete.resultat);
    if (requete.motif) donnees.append("motif", requete.motif);
    donnees.append("decideurNom", requete.decideurNom);
    donnees.append("dateDecision", requete.dateDecision);
    donnees.append("mode", requete.mode);
    if (fichier) donnees.append("fichier", fichier);
    return decisionsApi.fetch<DecisionResponse>("", { method: "POST", body: donnees });
}

//Intégration : récupère les décisions d'un objet.
export async function listerDecisions(typeObjet: string, idObjet: string): Promise<DecisionResponse[]> {
    const parametres = new URLSearchParams({ typeObjet, idObjet });
    return decisionsApi.fetch<DecisionResponse[]>(`?${parametres}`);
}