import { Link, useParams } from "react-router";
import DecisionsListe from "../../../components/decision/DecisionsListe";
import Fiche from "../../../components/fiche/Fiche";
import Table from "../../../components/table/Table";
import { useChargement } from "../../../hooks/useChargement";
import { listerDecisions } from "../../../services/decisionApi";
import { consulterOrdreMission } from "../../../services/ordreMissionApi";
import type { AgentResponse } from "../../../types/agent";
import type { Colonne } from "../../../types/colonne";
import type { DecisionResponse } from "../../../types/decision";
import type { SectionFiche } from "../../../types/fiche";
import type { OrdreMissionResponse } from "../../../types/ordreMission";
import { formaterDate } from "../../../utils/date";
import { STATUTS } from "../../../utils/statuts";

const colonnesAgents: Colonne<AgentResponse>[] = [
    { cle: "matricule", titre: "Matricule" },
    { cle: "nom", titre: "Agent", afficher: (agent) => `${agent.prenom} ${agent.nom}` },
    { cle: "fonction", titre: "Fonction" },
];

// Affichage : description de la fiche de l'ordre de mission
const sectionsOrdre = (decisions: DecisionResponse[]): SectionFiche<OrdreMissionResponse>[] => [
    {
        titre: "Ordre de mission",
        champs: [
            { cle: "idOrdreMission", libelle: "Numéro" },
            { cle: "libelleStatut", libelle: "Statut" },
            { cle: "destination", libelle: "Destination" },
            { cle: "motif", libelle: "Motif" },
            { cle: "moyenTransport", libelle: "Moyen de transport", afficher: (o) => (o.moyenTransport === "TERRE" ? "Terre" : "Véhicule") },
            { cle: "dateEmission", libelle: "Date d'émission", afficher: (o) => formaterDate(o.dateEmission) },
            {
                cle: "idIntervention",
                libelle: "Intervention",
                afficher: (o) => <Link to={`/interventions/${o.idIntervention}`}>{o.idIntervention}</Link>,
            },
        ],
    },
    {
        titre: "Agents",
        champs: [
            {
                cle: "agents",
                libelle: "Agents de la mission",
                afficher: (o) => (
                    <Table colonnes={colonnesAgents} lignes={o.agents} obtenirCle={(agent) => agent.idAgent} messageVide="Aucun agent." />
                ),
            },
        ],
    },
    {
        titre: "Décisions",
        champs: [{ cle: "decisions", libelle: "Décisions enregistrées", afficher: () => <DecisionsListe decisions={decisions} /> }],
    },
];

const ChargementFiche = ({ idOrdreMission }: { idOrdreMission: string }) => {
    const { donnees: ordre, chargement, erreur } = useChargement<OrdreMissionResponse | null>(
        () => consulterOrdreMission(idOrdreMission), null, [idOrdreMission]);
    const { donnees: decisions, chargement: chargementDecisions, erreur: erreurDecisions } =
        useChargement<DecisionResponse[]>(() => listerDecisions("ORDRE_MISSION", idOrdreMission), [], [idOrdreMission]);

    const erreurChargement = erreur ?? erreurDecisions;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementDecisions || !ordre) return <p>Chargement...</p>;

    const actions = (
        <>
            <Link className="btn" to={`/interventions/${ordre.idIntervention}`}>Retour à l'intervention</Link>
            {ordre.idStatut === STATUTS.ordreMission.etabli && (
                <Link className="btn" to={`/ordres-mission/${ordre.idOrdreMission}/decision-maire`}>Décision du maire</Link>
            )}
        </>
    );

    return (
        <Fiche
            titre={`Ordre de mission ${ordre.idOrdreMission}`}
            donnees={ordre}
            sections={sectionsOrdre(decisions)}
            actions={actions}
        />
    );
};

const OrdreMissionFiche = () => {
    const { idOrdreMission } = useParams();
    if (!idOrdreMission) return <p role="alert">Ordre de mission introuvable.</p>;
    return <ChargementFiche key={idOrdreMission} idOrdreMission={idOrdreMission} />;
};

export default OrdreMissionFiche;