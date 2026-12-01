import type { PieceJointeResponse } from "../types/pieceJointe";
import { apiFetch, apiFetchBlob } from "./apiClient";

//Intégration : récupère les pièces actives d'un objet.
export async function listerPiecesJointes(typeObjet: string, idObjet: string): Promise<PieceJointeResponse[]> {
    const parametres = new URLSearchParams({ typeObjet, idObjet });
    return apiFetch<PieceJointeResponse[]>(`/api/socle/piece-jointe?${parametres}`);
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
    return apiFetch<PieceJointeResponse>("/api/socle/piece-jointe", {
        method: "POST",
        body: donnees,
    });
}

//Intégration : télécharge le contenu d'une pièce.
export async function telechargerPieceJointe(idPieceJointe: string): Promise<Blob> {
    return apiFetchBlob(`/api/socle/piece-jointe/${idPieceJointe}/fichier`);
}

//Intégration : retire une pièce active.
export async function retirerPieceJointe(idPieceJointe: string): Promise<void> {
    return apiFetch<void>(`/api/socle/piece-jointe/${idPieceJointe}/desactivation`, {
        method: "PATCH",
    });
}