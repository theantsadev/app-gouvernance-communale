import { useState, type ReactNode } from "react";
import { useNavigate } from "react-router";
import ChampModeEtScan from "../../../components/form/ChampModeEtScan";
import FormEntite from "../../../components/ui/form/FormEntite";
import { enregistrerDecision } from "../../../services/decisionApi";
import type { ResultatDecision, TypeDecision } from "../../../types/decision";
import type { ModeSaisie } from "../../../types/saisie";
import { maintenantPourInput } from "../../../utils/date";
import { defEntite } from "../../../utils/entiteMeta";
import { erreurChamp } from "../../../utils/formulaire";

type DecisionPageProps = {
    typeDecision: TypeDecision;  // ex. "DECISION_DEVIS_MAIRE"
    idObjet: string;             // l'objet décidé (devis, ordre de mission...)
    titre: string;               // ex. "Valider le devis"
    libelleBouton: string;       // ex. "Valider la décision"
    cheminRetour: string;        // page où revenir (fiche), après la décision ou en annulant
    contexte?: ReactNode;             // ce qui est décidé (ex. résumé du devis), affiché sous le titre
};

type DecisionValeurs = {
    resultat: ResultatDecision | "";
    motif: string;
    decideurNom: string;
    dateDecision: string;
};

// Affichage : description des champs de la décision, d'après la maquette « valider devis »
const decisionMeta = defEntite<DecisionValeurs>({
    decideurNom: { label: "Nom du décideur", required: true, autoComplete: "off" },
    resultat: {
        label: "Résultat",
        type: "select",
        required: true,
        source: async () => [
            { valeur: "FAVORABLE", libelle: "Favorable" },
            { valeur: "DEFAVORABLE", libelle: "Défavorable" },
        ],
    },
    motif: {
        label: "Motif",
        type: "textarea",
        required: (valeurs) => valeurs.resultat === "DEFAVORABLE",   // obligatoire si défavorable
    },
    dateDecision: { label: "Date de décision", type: "datetime-local", required: true },
});

const DecisionPage = ({ typeDecision, idObjet, titre, libelleBouton, cheminRetour, contexte }: DecisionPageProps) => {
    const navigate = useNavigate();
    const [mode, setMode] = useState<ModeSaisie | "">("");
    const [fichier, setFichier] = useState<File | null>(null);

    // Intégration : appelle l'API puis revient à la fiche
    const envoyer = async (saisie: DecisionValeurs) => {
        if (!saisie.resultat) throw erreurChamp("resultat", "Choisissez un résultat.");
        if (saisie.resultat === "DEFAVORABLE" && !saisie.motif.trim()) {
            throw erreurChamp("motif", "Le motif est obligatoire pour une décision défavorable.");
        }
        if (!mode) throw erreurChamp("mode", "Choisissez le mode : papier ou électronique.");
        if (mode === "PAPIER" && !fichier) throw erreurChamp("fichier", "Le scan de la décision papier est obligatoire.");

        await enregistrerDecision(
            {
                typeDecision,
                idObjet,
                resultat: saisie.resultat,
                motif: saisie.motif.trim() || null,
                decideurNom: saisie.decideurNom.trim(),
                dateDecision: saisie.dateDecision,
                mode,
            },
            mode === "PAPIER" ? fichier : null,
        );
        navigate(cheminRetour);
    };

    return (
        <section aria-labelledby="decision-titre">
            <h1 id="decision-titre">{titre}</h1>
            {contexte}
            <FormEntite
                meta={decisionMeta}
                envoyer={envoyer}
                valeursDepart={{ dateDecision: maintenantPourInput() }}
                libelleBouton={libelleBouton}
                libelleBoutonEnCours="Enregistrement..."
            >
                <ChampModeEtScan
                    mode={mode}
                    onModeChange={setMode}
                    fichier={fichier}
                    onFichierChange={setFichier}
                    libelleFichier="Scan de la décision papier"
                />
                <button type="button" onClick={() => navigate(cheminRetour)}>Annuler</button>
            </FormEntite>
        </section>
    );
};

export default DecisionPage;