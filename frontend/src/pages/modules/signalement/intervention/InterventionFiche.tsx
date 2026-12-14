import { Link, useParams } from "react-router";
import Fiche from "../../../../components/ui/fiche/Fiche";
import Table from "../../../../components/ui/table/Table";
import { useChargement } from "../../../../hooks/useChargement";
import { consulterIntervention } from "../../../../services/interventionApi";
import { listerOrdresMission } from "../../../../services/ordreMissionApi";
import type { AgentResponse } from "../../../../types/agent";
import type { Colonne } from "../../../../types/colonne";
import type { SectionFiche } from "../../../../types/fiche";
import type { InterventionResponse } from "../../../../types/intervention";
import type { OrdreMissionResponse } from "../../../../types/ordreMission";
import { formaterDate } from "../../../../utils/date";
import { formaterMontant } from "../../../../utils/montant";
import { STATUTS } from "../../../../utils/statuts";

const colonnesAgents: Colonne<AgentResponse>[] = [
    { cle: "matricule", titre: "Matricule" },
    { cle: "nom", titre: "Agent", afficher: (agent) => `${agent.prenom} ${agent.nom}` },
    { cle: "fonction", titre: "Fonction" },
    { cle: "nomFkt", titre: "FKT", afficher: (agent) => agent.nomFkt ?? "—" },
];

const sectionsIntervention = (
    ordresMission: OrdreMissionResponse[],
    intervention: InterventionResponse,
): SectionFiche<InterventionResponse>[] => {
    const sectionCloture: SectionFiche<InterventionResponse> | null =
        intervention.idStatut === STATUTS.intervention.cloturee
            ? {
                titre: "Clôture",
                champs: [
                    { cle: "rapport", libelle: "Rapport" },
                    {
                        cle: "coutReel",
                        libelle: "Coût réel",
                        afficher: (i) => i.coutReel === null ? null : `${formaterMontant(i.coutReel)} Ar`,
                    },
                    {
                        cle: "dateCloture",
                        libelle: "Date de clôture",
                        afficher: (i) => i.dateCloture ? formaterDate(i.dateCloture) : null,
                    },
                ],
            }
            : null;

    return [
        {
            titre: "Intervention",
            champs: [
                { cle: "idIntervention", libelle: "Numéro" },
                { cle: "libelleStatut", libelle: "Statut" },
                { cle: "datePrevue", libelle: "Date prévue", afficher: (i) => formaterDate(i.datePrevue) },
                {
                    cle: "idObjet",
                    libelle: "Objet lié",
                    afficher: (i) => i.typeObjet === "SIGNALEMENT"
                        ? <Link to={`/signalements/${i.idObjet}`}>{i.idObjet}</Link>
                        : i.idObjet,
                },
            ],
        },
        {
            titre: "Agents",
            champs: [
                {
                    cle: "agents",
                    libelle: "Agents affectés",
                    afficher: (i) => (
                        <Table
                            colonnes={colonnesAgents}
                            lignes={i.agents}
                            obtenirCle={(agent) => agent.idAgent}
                            messageVide="Aucun agent."
                        />
                    ),
                },
            ],
        },
        {
            titre: "Ordres de mission",
            champs: [
                {
                    cle: "idIntervention",
                    libelle: "Ordres de mission",
                    afficher: () => ordresMission.length === 0
                        ? "Aucun ordre de mission"
                        : (
                            <ul>
                                {ordresMission.map((ordre) => (
                                    <li key={ordre.idOrdreMission}>
                                        <Link to={`/ordres-mission/${ordre.idOrdreMission}`}>{ordre.idOrdreMission}</Link>
                                        {" — "}{ordre.libelleStatut}{" — "}{formaterDate(ordre.dateEmission)}
                                    </li>
                                ))}
                            </ul>
                        ),
                },
            ],
        },
        ...(sectionCloture ? [sectionCloture] : []),
    ];
};

const ChargementFiche = ({ idIntervention }: { idIntervention: string }) => {
    const { donnees: intervention, chargement, erreur } = useChargement<InterventionResponse | null>(
        () => consulterIntervention(idIntervention), null, [idIntervention]);
    const { donnees: ordresMission, chargement: chargementOrdres, erreur: erreurOrdres } =
        useChargement<OrdreMissionResponse[]>(
            () => listerOrdresMission(idIntervention), [], [idIntervention]);

    const erreurChargement = erreur ?? erreurOrdres;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementOrdres || !intervention) return <p>Chargement...</p>;

    const dernierOrdre = ordresMission[ordresMission.length - 1];
    const peutEtablirOrdre = intervention.idStatut === STATUTS.intervention.planifiee
        && (!dernierOrdre
            || dernierOrdre.idStatut === STATUTS.ordreMission.refuse
            || dernierOrdre.idStatut === STATUTS.ordreMission.annule);
    const actions = (
        <>
            {peutEtablirOrdre && (
                <Link className="btn" to={`/interventions/${idIntervention}/ordres-mission/creer`}>
                    Établir un ordre de mission
                </Link>
            )}
            {intervention.idStatut === STATUTS.intervention.realisee && (
                <Link className="btn" to={`/interventions/${idIntervention}/cloture`}>Clôturer</Link>
            )}
            <Link className="btn" to={`/signalements/${intervention.idObjet}`}>Retour au signalement</Link>
        </>
    );

    return (
        <Fiche
            titre={`Intervention ${intervention.idIntervention}`}
            donnees={intervention}
            sections={sectionsIntervention(ordresMission, intervention)}
            actions={actions}
        />
    );
};

const InterventionFiche = () => {
    const { idIntervention } = useParams();
    if (!idIntervention) return <p role="alert">Intervention introuvable.</p>;
    return <ChargementFiche key={idIntervention} idIntervention={idIntervention} />;
};

export default InterventionFiche;
