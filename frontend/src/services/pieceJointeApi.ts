import type { PieceJointeResponse } from "../types/pieceJointe";
import { creerApiRessource } from "./resourceApi";

const pjApi = creerApiRessource("/api/socle/pieces-jointes");

//Intégration : récupère les pièces actives d'un objet.
export async function listerPiecesJointes(typeObjet: string, idObjet: string): Promise<PieceJointeResponse[]> {
    const parametres = new URLSearchParams({ typeObjet, idObjet });
    return pjApi.fetch<PieceJointeResponse[]>(`?${parametres}`);
}

//Intégration : envoie un fichier lié à un objet.
export async function ajouterPieceJointe(
    typeObjet: string,
    idObjet: string,
    categorie: string,
    fichier: File,
): Promise<PieceJointeResponse> {
    const donnees = new FormData();
    donnees.append("typeObjet", typeObjet);
    donnees.append("idObjet", idObjet);
    donnees.append("categorie", categorie);
    donnees.append("fichier", fichier);
    return pjApi.fetch<PieceJointeResponse>("", {
        method: "POST",
        body: donnees,
    });
}

//Intégration : télécharge le contenu d'une pièce.
export async function telechargerPieceJointe(idPieceJointe: string): Promise<Blob> {
    return pjApi.fetchBlob(`/${idPieceJointe}/fichier`);
}

//Intégration : retire une pièce active.
export async function retirerPieceJointe(idPieceJointe: string): Promise<void> {
    return pjApi.fetch<void>(`/${idPieceJointe}/desactivation`, {
        method: "PATCH",
    });
}