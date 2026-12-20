import { useNavigate, useParams } from "react-router";
import FormEntite from "../../../../components/ui/form/FormEntite";
import { useChargement } from "../../../../hooks/useChargement";
import { consulterAgent, creerAgent, modifierAgent } from "../../../../services/agentApi";
import { listerFkt, listerServices } from "../../../../services/referentielApi";
import type { AgentRequest, AgentResponse } from "../../../../types/agent";
import { defEntite, versOptionsSelect } from "../../../../utils/entiteMeta";

// Valeurs du formulaire : à plat (équivalent de l'entité)
type AgentValeurs = {
    matricule: string;
    nom: string;
    prenom: string;
    telephone: string;
    fonction: string;
    idService: string;
    idFkt: string;
    disponible: string;   // "true" ou "false"
};

// Intégration : transforme les valeurs à plat en AgentRequest (un champ vide devient null)
const versAgentRequest = (saisie: AgentValeurs): AgentRequest => ({
    matricule: saisie.matricule,
    nom: saisie.nom,
    prenom: saisie.prenom,
    fonction: saisie.fonction,
    telephone: saisie.telephone || null,
    disponible: saisie.disponible === "true",
    idService: saisie.idService,
    idFkt: saisie.idFkt || null,
});

// Intégration : transforme un agent existant en valeurs du formulaire (modification)
const versAgentValeurs = (agent: AgentResponse): AgentValeurs => ({
    matricule: agent.matricule,
    nom: agent.nom,
    prenom: agent.prenom,
    telephone: agent.telephone ?? "",
    fonction: agent.fonction,
    idService: agent.idService,
    idFkt: agent.idFkt ?? "",
    disponible: String(agent.disponible),
});

// Affichage : description de l'entité Agent
const agentMeta = defEntite<AgentValeurs>({
    matricule: { label: "Matricule", required: true, autoComplete: "off", section: "Identité" },

    nom: { label: "Nom", required: true, autoComplete: "off", section: "Identité" },

    prenom: { label: "Prénom", required: true, autoComplete: "off", section: "Identité" },

    telephone: { label: "Téléphone", type: "tel", autoComplete: "off", section: "Identité" },

    fonction: { label: "Fonction", required: true, autoComplete: "off", section: "Affectation" },

    idService: {
        label: "Service", type: "select", required: true, section: "Affectation",
        source: async () => versOptionsSelect(await listerServices()),
    },

    idFkt: {
        label: "FKT d'affectation", type: "select", section: "Affectation",
        source: async () => versOptionsSelect(await listerFkt()),
    },

    disponible: {
        label: "Disponible", type: "select", required: true, section: "Affectation",
        source: async () => [
            { valeur: "true", libelle: "Oui" },
            { valeur: "false", libelle: "Non" },
        ],
    },
});

// Affichage : formulaire commun à la création (agent absent) et à la modification
const AgentFormulaire = ({ agent }: { agent?: AgentResponse }) => {
    const navigate = useNavigate();

    // Intégration : appelle l'API puis redirige vers la liste
    const envoyer = async (saisie: AgentValeurs) => {
        const requete = versAgentRequest(saisie);
        if (agent) {
            await modifierAgent(agent.idAgent, requete);
        } else {
            await creerAgent(requete);
        }
        navigate("/agents");
    };

    return (
        <section aria-labelledby="agent-titre">
            <h1 id="agent-titre">{agent ? "Modifier un agent" : "Créer un agent"}</h1>
            <FormEntite
                meta={agentMeta}
                envoyer={envoyer}
                valeursDepart={agent ? versAgentValeurs(agent) : { disponible: "true" }}
                libelleBouton={agent ? "Enregistrer les modifications" : "Créer l'agent"}
                libelleBoutonEnCours={agent ? "Enregistrement..." : "Création..."}
            />
        </section>
    );
};

// Intégration : charge l'agent avant d'afficher le formulaire (les valeurs de départ ne sont lues qu'une fois)
const AgentModification = ({ idAgent }: { idAgent: string }) => {
    const { donnees: agent, chargement, erreur } =
        useChargement<AgentResponse | null>(() => consulterAgent(idAgent), null, [idAgent]);

    if (erreur) return <p role="alert">{erreur.message}</p>;
    if (chargement || !agent) return <p>Chargement...</p>;
    return <AgentFormulaire agent={agent} />;
};

const AgentForm = () => {
    const { idAgent } = useParams();
    return idAgent ? <AgentModification key={idAgent} idAgent={idAgent} /> : <AgentFormulaire />;
};

export default AgentForm;