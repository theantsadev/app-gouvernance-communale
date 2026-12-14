import { Link, useNavigate, useParams } from "react-router";
import FormEntite from "../../../../components/ui/form/FormEntite";
import Table from "../../../../components/ui/table/Table";
import { useChargement } from "../../../../hooks/useChargement";
import { consulterIntervention } from "../../../../services/interventionApi";
import { etablirOrdreMission } from "../../../../services/ordreMissionApi";
import type { AgentResponse } from "../../../../types/agent";
import type { Colonne } from "../../../../types/colonne";
import type { InterventionResponse } from "../../../../types/intervention";
import type { MoyenTransport } from "../../../../types/ordreMission";
import { aujourdhuiPourInput, formaterDate } from "../../../../utils/date";
import { defEntite } from "../../../../utils/entiteMeta";
import { erreurChamp } from "../../../../utils/formulaire";
import { STATUTS } from "../../../../utils/statuts";

type OrdreMissionValeurs = {
    destination: string;
    motif: string;
    moyenTransport: MoyenTransport | "";
    dateEmission: string;
};

// Affichage : description des champs, d'après la maquette « établir ordre de mission »
const ordreMissionMeta = defEntite<OrdreMissionValeurs>({
    destination: { label: "Destination", required: true, autoComplete: "off" },
    motif: { label: "Motif", type: "textarea", required: true },
    moyenTransport: {
        label: "Moyen de transport",
        type: "select",
        required: true,
        source: async () => [
            { valeur: "TERRE", libelle: "Terre" },
            { valeur: "VEHICULE", libelle: "Véhicule" },
        ],
    },
    dateEmission: { label: "Date d'émission", type: "date", required: true },
});

const colonnesAgents: Colonne<AgentResponse>[] = [
    { cle: "matricule", titre: "Matricule" },
    { cle: "nom", titre: "Agent", afficher: (agent) => `${agent.prenom} ${agent.nom}` },
    { cle: "fonction", titre: "Fonction" },
    { cle: "nomFkt", titre: "FKT d'affectation", afficher: (agent) => agent.nomFkt ?? "—" },
];

const OrdreMissionFormulaire = ({ intervention }: { intervention: InterventionResponse }) => {
    const navigate = useNavigate();
    const cheminRetour = `/interventions/${intervention.idIntervention}`;

    // Intégration : contrôle, appelle l'API puis va à la fiche de l'ordre de mission
    const envoyer = async (saisie: OrdreMissionValeurs) => {
        if (!saisie.moyenTransport) throw erreurChamp("moyenTransport", "Choisissez le moyen de transport.");
        if (!saisie.destination.trim()) throw erreurChamp("destination", "La destination est obligatoire.");
        if (!saisie.motif.trim()) throw erreurChamp("motif", "Le motif est obligatoire.");

        const ordre = await etablirOrdreMission({
            idIntervention: intervention.idIntervention,
            destination: saisie.destination.trim(),
            motif: saisie.motif.trim(),
            moyenTransport: saisie.moyenTransport,
            dateEmission: saisie.dateEmission,
        });
        navigate(`/ordres-mission/${ordre.idOrdreMission}`);
    };

    return (
        <section aria-labelledby="ordre-mission-titre">
            <h1 id="ordre-mission-titre">Établir un ordre de mission</h1>
            <p>Intervention {intervention.idIntervention}, prévue le {formaterDate(intervention.datePrevue)}.</p>
            <FormEntite
                meta={ordreMissionMeta}
                envoyer={envoyer}
                valeursDepart={{ dateEmission: aujourdhuiPourInput() }}
                libelleBouton="Établir l'ordre de mission"
                libelleBoutonEnCours="Établissement en cours..."
            >
                <fieldset>
                    <legend>Agents (affectés à la planification)</legend>
                    <Table
                        colonnes={colonnesAgents}
                        lignes={intervention.agents}
                        obtenirCle={(agent) => agent.idAgent}
                        messageVide="Aucun agent affecté."
                    />
                </fieldset>
                <button type="button" onClick={() => navigate(cheminRetour)}>Annuler</button>
            </FormEntite>
        </section>
    );
};

// Intégration : charge l'intervention (agents et statut) avant d'afficher le formulaire
const ChargementOrdreMission = ({ idIntervention }: { idIntervention: string }) => {
    const { donnees: intervention, chargement, erreur } = useChargement<InterventionResponse | null>(
        () => consulterIntervention(idIntervention), null, [idIntervention]);

    if (erreur) return <p role="alert">{erreur.message}</p>;
    if (chargement || !intervention) return <p>Chargement...</p>;

    if (intervention.idStatut !== STATUTS.intervention.planifiee) {
        return (
            <section>
                <p role="alert">
                    Un ordre de mission ne s'établit que pour une intervention planifiée. Statut actuel : {intervention.libelleStatut}.
                </p>
                <Link to={`/interventions/${idIntervention}`}>Retour à l'intervention</Link>
            </section>
        );
    }
    return <OrdreMissionFormulaire intervention={intervention} />;
};

const OrdreMissionForm = () => {
    const { idIntervention } = useParams();
    if (!idIntervention) return <p role="alert">Intervention introuvable.</p>;
    return <ChargementOrdreMission key={idIntervention} idIntervention={idIntervention} />;
};

export default OrdreMissionForm;