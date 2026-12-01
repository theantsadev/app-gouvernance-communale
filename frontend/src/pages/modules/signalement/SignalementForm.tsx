import { useState } from "react";
import { useNavigate } from "react-router";
import FormEntite from "../../../components/form/FormEntite";
import ChampFichier from "../../../components/form/ChampFichier";
import { listerFkt, listerServices } from "../../../services/referentielApi";
import type { EntiteMeta } from "../../../types/entiteMeta";
import type { OptionSelect } from "../../../types/formulaire";
import { versOptionsSelect } from "../../../utils/entiteMeta";
import "../../../assets/css/signalement-style.css";

type SignalementValeurs = {
    nomDemandeur: string;
    prenomDemandeur: string;
    telephoneDemandeur: string;
    objet: string;
    idCanal: string;
    description: string;
    idFkt: string;
    idService: string;
    quartier: string;
    lot: string;
    dateLettre: string;
    dateReception: string;
};

const optionsCanaux: OptionSelect[] = [
    { valeur: "LETTRE", libelle: "Lettre" },
    { valeur: "APPEL", libelle: "Appel" },
    { valeur: "CONSTAT", libelle: "Constat" },
];

const signalementMeta: EntiteMeta<SignalementValeurs> = {
    nomDemandeur: { label: "Nom", autoComplete: "family-name", section: "Demandeur" },
    prenomDemandeur: { label: "Prénom", autoComplete: "given-name", section: "Demandeur" },
    telephoneDemandeur: { label: "Téléphone", type: "tel", autoComplete: "tel", section: "Demandeur" },
    objet: { label: "Objet", section: "Description du problème" },
    idCanal: {
        label: "Canal de réception",
        type: "select",
        required: true,
        section: "Description du problème",
        source: async () => optionsCanaux,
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
    dateLettre: { label: "Date de la lettre", type: "date", section: "Dates et pièces jointes" },
    dateReception: {
        label: "Date de réception",
        type: "date",
        required: true,
        section: "Dates et pièces jointes",
    },
};

const SignalementForm = () => {
    const navigate = useNavigate();
    const [lettre, setLettre] = useState<File | null>(null);
    const [photo, setPhoto] = useState<File | null>(null);

    const envoyer = async (_saisie: SignalementValeurs) => {
        throw new Error("L’enregistrement du signalement n’est pas encore intégré.");
    };

    return (
        <section className="signalement-page" aria-labelledby="signalement-titre">
            <header className="signalement-entete">
                <h1 id="signalement-titre">Enregistrer un signalement</h1>
                <p>Renseignez les informations reçues par lettre, appel ou constat.</p>
            </header>

            <div className="signalement-info" role="status">
                La saisie est en préparation. L’enregistrement n’est pas encore activé.
            </div>

            <div className="signalement-form">
                <FormEntite
                    meta={signalementMeta}
                    envoyer={envoyer}
                    libelleBouton="Enregistrer le signalement"
                    libelleBoutonEnCours="Enregistrement..."
                    soumissionDesactivee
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
                            <ChampFichier
                                field="photo"
                                label="Photo du problème"
                                accept="image/*"
                                fichier={photo}
                                onChange={setPhoto}
                            />
                        </div>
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
