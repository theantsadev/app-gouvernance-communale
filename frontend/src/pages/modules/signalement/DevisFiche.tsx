import { Link, useParams } from "react-router";
import DevisLignesTable from "../../../components/devis/DevisLignesTable";
import Fiche from "../../../components/fiche/Fiche";
import { useChargement } from "../../../hooks/useChargement";
import { listerDecisions } from "../../../services/decisionApi";
import { consulterDevis } from "../../../services/devisApi";
import type { DecisionResponse, TypeDecision } from "../../../types/decision";
import type { DevisResponse } from "../../../types/devis";
import type { SectionFiche } from "../../../types/fiche";
import { formaterDateHeure } from "../../../utils/date";
import { formaterMontant } from "../../../utils/montant";
import { STATUTS } from "../../../utils/statuts";

const LIBELLES_DECISION: Record<TypeDecision, string> = {
    DECISION_DEVIS_MAIRE: "Décision du maire",
    DECISION_DEVIS_FINANCE: "Décision de la Finance",
};

// Affichage : description de la fiche devis
const sectionsDevis = (decisions: DecisionResponse[]): SectionFiche<DevisResponse>[] => [
    {
        titre: "Devis",
        champs: [
            { cle: "version", libelle: "Version" },
            { cle: "libelleStatut", libelle: "Statut" },
            { cle: "dateEtablissement", libelle: "Établi le", afficher: (d) => formaterDateHeure(d.dateEtablissement) },
            { cle: "montantTotal", libelle: "Montant total", afficher: (d) => `${formaterMontant(d.montantTotal)} Ar` },
            {
                cle: "idSignalement",
                libelle: "Signalement",
                afficher: (d) => <Link to={`/signalements/${d.idSignalement}`}>{d.idSignalement}</Link>,
            },
        ],
    },
    {
        titre: "Lignes",
        champs: [
            { cle: "lignes", libelle: "Lignes du devis", afficher: (d) => <DevisLignesTable lignes={d.lignes} /> },
        ],
    },
    {
        titre: "Décisions",
        champs: [
            {
                cle: "decisions",
                libelle: "Décisions enregistrées",
                afficher: () => decisions.length === 0 ? "Aucune décision" : (
                    <ul>
                        {decisions.map((decision) => (
                            <li key={decision.idDecision}>
                                {LIBELLES_DECISION[decision.typeDecision]} :{" "}
                                {decision.resultat === "FAVORABLE" ? "favorable" : "défavorable"} — {decision.decideurNom},{" "}
                                {formaterDateHeure(decision.dateDecision)} ({decision.mode === "PAPIER" ? "papier" : "électronique"})
                                {decision.motif ? ` — Motif : ${decision.motif}` : ""}
                            </li>
                        ))}
                    </ul>
                ),
            },
        ],
    },
];

// Intégration : charge le devis et ses décisions avant d'afficher la fiche
const ChargementFiche = ({ idDevis }: { idDevis: string }) => {
    const { donnees: devis, chargement, erreur } = useChargement<DevisResponse | null>(
        () => consulterDevis(idDevis), null, [idDevis]);
    const { donnees: decisions, chargement: chargementDecisions, erreur: erreurDecisions } =
        useChargement<DecisionResponse[]>(() => listerDecisions("DEVIS", idDevis), [], [idDevis]);

    const erreurChargement = erreur ?? erreurDecisions;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementDecisions || !devis) return <p>Chargement...</p>;
    const decisionFinanceEnregistree = decisions.some(
        (decision) => decision.typeDecision === "DECISION_DEVIS_FINANCE");
    const actions = (
        <>
            <Link className="btn" to={`/signalements/${devis.idSignalement}`}>Retour au signalement</Link>
            {devis.idStatut === STATUTS.devis.soumisAuMaire && (
                <Link className="btn" to={`/devis/${devis.idDevis}/decision-maire`}>Décision du maire</Link>
            )}
            {devis.idStatut === STATUTS.devis.valide && !decisionFinanceEnregistree && (
                <Link className="btn" to={`/devis/${devis.idDevis}/decision-finance`}>Décision de la Finance</Link>
            )}
        </>
    );

    return (
        <Fiche
            titre={`Devis ${devis.idDevis} (version ${devis.version})`}
            donnees={devis}
            sections={sectionsDevis(decisions)}
            actions={actions}
        />
    );
};

const DevisFiche = () => {
    const { idDevis } = useParams();
    if (!idDevis) return <p role="alert">Devis introuvable.</p>;
    return <ChargementFiche key={idDevis} idDevis={idDevis} />;
};

export default DevisFiche;