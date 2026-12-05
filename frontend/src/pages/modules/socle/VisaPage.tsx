import { useState } from "react";
import { useNavigate } from "react-router";
import ChampModeEtScan from "../../../components/form/ChampModeEtScan";
import FormEntite from "../../../components/form/FormEntite";
import { enregistrerVisa } from "../../../services/visaApi";
import type { ApiError } from "../../../types/api";
import type { ModeSaisie } from "../../../types/saisie";
import type { TypeVisa } from "./../../../types/visa";
import { maintenantPourInput } from "../../../utils/date";
import { defEntite } from "../../../utils/entiteMeta";

type PageVisaProps = {
    typeVisa: TypeVisa;          // ex. "VISA_FKT"
    idObjet: string;             // l'objet visé (signalement, descente...)
    titre: string;               // ex. "Viser le signalement"
    libelleBouton: string;       // ex. "Viser FKT"
    cheminRetour: string;        // page où revenir (fiche), après le visa ou en annulant
};

type VisaValeurs = {
    signataireNom: string;
    signataireFonction: string;
    dateVisa: string;
};

// Affichage : description des champs du visa, d'après la maquette « viser FKT »
const visaMeta = defEntite<VisaValeurs>({
    signataireNom: { label: "Nom du signataire", required: true, autoComplete: "off" },
    signataireFonction: { label: "Fonction du signataire", autoComplete: "off" },
    dateVisa: { label: "Date du visa", type: "datetime-local", required: true },
});

// Intégration : erreur de saisie locale, au même format que celles de l'API
const erreurChamp = (champ: string, message: string) =>
    ({ code: "FORMULAIRE_INVALIDE", message, champ }) satisfies ApiError;

const PageVisa = ({ typeVisa, idObjet, titre, libelleBouton, cheminRetour }: PageVisaProps) => {
    const navigate = useNavigate();
    const [mode, setMode] = useState<ModeSaisie | "">("");
    const [fichier, setFichier] = useState<File | null>(null);

    // Intégration : appelle l'API puis revient à la fiche
    const envoyer = async (saisie: VisaValeurs) => {
        if (!mode) throw erreurChamp("mode", "Choisissez le mode : papier ou électronique.");
        if (mode === "PAPIER" && !fichier) throw erreurChamp("fichier", "Le scan du visa papier est obligatoire.");

        await enregistrerVisa(
            {
                typeVisa,
                idObjet,
                signataireNom: saisie.signataireNom,
                signataireFonction: saisie.signataireFonction || null,
                dateVisa: saisie.dateVisa,
                mode,
            },
            mode === "PAPIER" ? fichier : null,
        );
        navigate(cheminRetour);
    };

    return (
        <section aria-labelledby="visa-titre">
            <h1 id="visa-titre">{titre}</h1>
            <FormEntite
                meta={visaMeta}
                envoyer={envoyer}
                valeursDepart={{ dateVisa: maintenantPourInput() }}
                libelleBouton={libelleBouton}
                libelleBoutonEnCours="Enregistrement..."
            >
                <ChampModeEtScan
                    mode={mode}
                    onModeChange={setMode}
                    fichier={fichier}
                    onFichierChange={setFichier}
                    libelleFichier="Scan du visa papier"
                />
                <button type="button" onClick={() => navigate(cheminRetour)}>Annuler</button>
            </FormEntite>
        </section>
    );
};

export default PageVisa;