import { useState } from "react";
import { useActionLigne } from "../../../hooks/useActionLigne";
import { useChargement } from "../../../hooks/useChargement";
import {
    ajouterPieceJointe,
    listerPiecesJointes,
    retirerPieceJointe,
    telechargerPieceJointe,
} from "../../../services/pieceJointeApi";
import type { Colonne } from "../../../types/colonne";
import type { PieceJointeResponse } from "../../../types/pieceJointe";
import { TYPES_PIECE_JOINTE, enregistrerFichier, formaterTaille } from "../../../utils/fichier";
import ChampFichier from "../../ui/form/ChampFichier";
import Table from "../../ui/table/Table";

type PiecesJointesProps = {
    typeObjet: string;     // ex. "SIGNALEMENT"
    idObjet: string;
    categorie: string;     // catégorie donnée aux fichiers ajoutés, ex. "Scan de lettre"
    titre?: string;
};

// Affichage : liste, ajout, téléchargement et retrait des pièces jointes d'un objet
const PiecesJointes = ({ typeObjet, idObjet, categorie, titre = "Pièces jointes" }: PiecesJointesProps) => {
    const { donnees: pieces, chargement, erreur, recharger } = useChargement<PieceJointeResponse[]>(
        () => listerPiecesJointes(typeObjet, idObjet), [], [typeObjet, idObjet]);
    const { actionEnCours, erreurAction, executer } = useActionLigne();
    const [fichier, setFichier] = useState<File | null>(null);

    const ajouter = () => {
        if (!fichier) return;
        void executer("ajout", async () => {
            await ajouterPieceJointe(typeObjet, idObjet, categorie, fichier);
            setFichier(null);
            recharger();
        });
    };

    const telecharger = (piece: PieceJointeResponse) => {
        void executer(piece.idPieceJointe, async () => {
            enregistrerFichier(await telechargerPieceJointe(piece.idPieceJointe), piece.nomOriginal);
        });
    };

    const retirer = (piece: PieceJointeResponse) => {
        if (!window.confirm(`Retirer le fichier « ${piece.nomOriginal} » ?`)) return;
        void executer(piece.idPieceJointe, async () => {
            await retirerPieceJointe(piece.idPieceJointe);
            recharger();
        });
    };

    const colonnes: Colonne<PieceJointeResponse>[] = [
        { cle: "categorie", titre: "Catégorie" },
        { cle: "nomOriginal", titre: "Fichier" },
        { cle: "taille", titre: "Taille", afficher: (p) => (p.taille == null ? "—" : formaterTaille(p.taille)) },
        { cle: "dateAjout", titre: "Ajouté le", afficher: (p) => new Date(p.dateAjout).toLocaleDateString("fr-FR") },
        {
            cle: "actions",
            titre: "Actions",
            afficher: (p) => (
                <>
                    <button type="button" disabled={actionEnCours === p.idPieceJointe} onClick={() => telecharger(p)}>
                        Télécharger
                    </button>
                    <button type="button" disabled={actionEnCours === p.idPieceJointe} onClick={() => retirer(p)}>
                        Retirer
                    </button>
                </>
            ),
        },
    ];

    return (
        <section>
            <h2>{titre}</h2>

            {erreur && <p role="alert">{erreur.message}</p>}
            {erreurAction && <p role="alert">{erreurAction}</p>}

            <Table
                colonnes={colonnes}
                lignes={pieces}
                obtenirCle={(p) => p.idPieceJointe}
                messageVide={chargement ? "Chargement..." : "Aucun fichier joint."}
            />

            <ChampFichier
                field={`piece-jointe-${typeObjet}-${idObjet}`}
                label={`Ajouter : ${categorie}`}
                accept={TYPES_PIECE_JOINTE}
                fichier={fichier}
                onChange={setFichier}
            />
            <button type="button" disabled={!fichier || actionEnCours === "ajout"} onClick={ajouter}>
                {actionEnCours === "ajout" ? "Envoi..." : "Ajouter le fichier"}
            </button>
        </section>
    );
};

export default PiecesJointes;