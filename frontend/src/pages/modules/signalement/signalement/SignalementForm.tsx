import { useState } from "react";
import { useNavigate } from "react-router";
import ChampFichier from "../../../../components/ui/form/ChampFichier";
import FormEntite from "../../../../components/ui/form/FormEntite";
import { ajouterPieceJointe } from "../../../../services/pieceJointeApi";
import { listerCanaux, listerFkt, listerServices } from "../../../../services/referentielApi";
import { creerSignalement } from "../../../../services/signalementApi";
import type { EntiteMeta } from "../../../../types/entiteMeta";
import type { DemandeurRequest, SignalementRequest, SignalementResponse } from "../../../../types/signalement";
import { versOptionsSelect } from "../../../../utils/entiteMeta";
import { texteVersPoint } from "../../../../utils/point";
import DemandeursSelection from "../../socle/personne/components/DemandeursSelection";
import "../../../../assets/css/signalement-style.css";

type SignalementValeurs = {
    objet: string;
    description: string;
    quartier: string;
    lot: string;
    point: string;
    dateLettre: string;
    dateReception: string;
    idFkt: string;
    idService: string;
    idCanal: string;
};

const signalementMeta: EntiteMeta<SignalementValeurs> = {
    objet: { label: "Objet", section: "Description du problème" },
    idCanal: {
        label: "Canal de réception",
        type: "select",
        required: true,
        section: "Description du problème",
        source: async () => versOptionsSelect(await listerCanaux()),
    },
    description: {
        label: "Description",
        type: "textarea",
        required: true,
        section: "Description du problème",
    },
    idFkt: {
        label: "FKT",
        type: "select",
        required: true,
        section: "Localisation et service",
        source: async () => versOptionsSelect(await listerFkt()),
    },
    idService: {
        label: "Service chargé du traitement",
        type: "select",
        required: true,
        section: "Localisation et service",
        source: async () => versOptionsSelect(await listerServices()),
    },
    quartier: { label: "Quartier", section: "Localisation et service" },
    lot: { label: "Lot", section: "Localisation et service" },
    point: { label: "Point", type: "point", section: "Localisation" },
    dateLettre: { label: "Date de la lettre", type: "date", section: "Dates et pièces jointes" },
    dateReception: {
        label: "Date de réception",
        type: "date",
        required: true,
        section: "Dates et pièces jointes",
    },
};

const messageErreur = (cause: unknown): string => {
    if (cause instanceof Error) {
        return cause.message;
    }
    if (
        typeof cause === "object"
        && cause !== null
        && "message" in cause
        && typeof cause.message === "string"
    ) {
        return cause.message;
    }
    return "Une erreur inattendue est survenue pendant l’envoi du fichier.";
};

const versSignalementRequest = (
    saisie: SignalementValeurs,
    demandeurs: DemandeurRequest[],
): SignalementRequest => ({
    objet: saisie.objet.trim() || null,
    description: saisie.description,
    quartier: saisie.quartier.trim() || null,
    lot: saisie.lot.trim() || null,
    dateLettre: saisie.dateLettre || null,
    dateReception: saisie.dateReception,
    idFkt: saisie.idFkt,
    idService: saisie.idService,
    idCanal: saisie.idCanal,
    demandeurs,
    point: texteVersPoint(saisie.point),
});

type CreationTerminee = {
    signalement: SignalementResponse;
    erreursPieces: string[];
};

type PhotoSaisie = {
    cle: number;
    fichier: File | null;
};

const SignalementForm = () => {
    const navigate = useNavigate();
    const [demandeurs, setDemandeurs] = useState<DemandeurRequest[]>([]);
    const [lettre, setLettre] = useState<File | null>(null);
    const [photos, setPhotos] = useState<PhotoSaisie[]>([{ cle: 0, fichier: null }]);
    const [prochainePhoto, setProchainePhoto] = useState(1);
    const [creationTerminee, setCreationTerminee] = useState<CreationTerminee | null>(null);

    const envoyer = async (saisie: SignalementValeurs) => {
        const signalement = await creerSignalement(versSignalementRequest(saisie, demandeurs));
        const pieces = [
            lettre ? { fichier: lettre, categorie: "Scan de la lettre" } : null,
            ...photos.map(({ fichier }) => fichier
                ? { fichier, categorie: "Photo du problème" }
                : null),
        ].filter((piece): piece is { fichier: File; categorie: string } => piece !== null);
        const resultats = await Promise.allSettled(
            pieces.map((piece) => ajouterPieceJointe(
                "SIGNALEMENT",
                signalement.idSignalement,
                piece.categorie,
                piece.fichier,
            )),
        );
        const erreursPieces = resultats.flatMap((resultat, index) =>
            resultat.status === "rejected"
                ? [`${pieces[index].categorie} : ${messageErreur(resultat.reason)}`]
                : []);
        setCreationTerminee({ signalement, erreursPieces });
    };

    const reinitialiser = () => {
        setCreationTerminee(null);
        setDemandeurs([]);
        setLettre(null);
        setPhotos([{ cle: 0, fichier: null }]);
        setProchainePhoto(1);
    };

    if (creationTerminee) {
        return (
            <section className="signalement-page signalement-succes" aria-labelledby="signalement-succes-titre">
                <h1 id="signalement-succes-titre">Signalement enregistré</h1>
                <p>
                    Numéro d’arrivée : <strong>{creationTerminee.signalement.idSignalement}</strong>
                </p>
                <p>Statut : Reçu</p>
                {creationTerminee.erreursPieces.length > 0 && (
                    <div className="form-erreur" role="alert">
                        <p>Le signalement est enregistré, mais certaines pièces jointes n’ont pas été envoyées :</p>
                        <ul>
                            {creationTerminee.erreursPieces.map((erreur) => <li key={erreur}>{erreur}</li>)}
                        </ul>
                    </div>
                )}
                <button className="signalement-annuler" type="button" onClick={reinitialiser}>
                    Créer un autre signalement
                </button>
            </section>
        );
    }

    return (
        <section className="signalement-page" aria-labelledby="signalement-titre">
            <header className="signalement-entete">
                <h1 id="signalement-titre">Enregistrer un signalement</h1>
                <p>Renseignez les informations reçues par lettre, appel ou constat.</p>
            </header>

            <div className="signalement-form">
                <FormEntite
                    meta={signalementMeta}
                    envoyer={envoyer}
                    libelleBouton="Enregistrer le signalement"
                    libelleBoutonEnCours="Enregistrement..."
                    avantChamps={
                        <DemandeursSelection
                            demandeurs={demandeurs}
                            modifierDemandeurs={setDemandeurs}
                        />
                    }
                >
                    <section className="signalement-fichiers" aria-labelledby="signalement-fichiers-titre">
                        <h2 id="signalement-fichiers-titre">Pièces jointes</h2>
                        <div className="signalement-grille">
                            <ChampFichier
                                field="lettre"
                                label="Scan de la lettre"
                                accept=".pdf,.jpg,.jpeg,.png"
                                fichier={lettre}
                                onChange={setLettre}
                            />
                            {photos.map(({ cle, fichier }, index) => (
                                <div key={cle}>
                                    <ChampFichier
                                        field={`photo-${cle}`}
                                        label={`Photo du problème ${index + 1}`}
                                        accept="image/*"
                                        fichier={fichier}
                                        onChange={(nouveauFichier) => setPhotos((actuelles) =>
                                            actuelles.map((actuelle) =>
                                                actuelle.cle === cle
                                                    ? { ...actuelle, fichier: nouveauFichier }
                                                    : actuelle))}
                                    />
                                    {photos.length > 1 && (
                                        <button
                                            type="button"
                                            onClick={() => setPhotos((actuelles) =>
                                                actuelles.filter((actuelle) => actuelle.cle !== cle))}
                                        >
                                            Retirer cette photo
                                        </button>
                                    )}
                                </div>
                            ))}
                        </div>
                        <button
                            type="button"
                            onClick={() => {
                                setPhotos((actuelles) => [...actuelles, { cle: prochainePhoto, fichier: null }]);
                                setProchainePhoto((cle) => cle + 1);
                            }}
                        >
                            Ajouter une autre photo
                        </button>
                    </section>
                    <button className="signalement-annuler" type="button" onClick={() => navigate("/")}>
                        Annuler
                    </button>
                </FormEntite>
            </div>
        </section>
    );
};

export default SignalementForm;
