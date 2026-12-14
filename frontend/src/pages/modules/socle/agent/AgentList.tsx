import { Link } from "react-router";
import Table from "../../../../components/ui/table/Table";
import { useActionLigne } from "../../../../hooks/useActionLigne";
import { useChargement } from "../../../../hooks/useChargement";
import { desactiverAgent, listerAgents } from "../../../../services/agentApi";
import type { AgentResponse } from "../../../../types/agent";
import type { Colonne } from "../../../../types/colonne";

const AgentList = () => {
    const { donnees: agents, chargement, erreur, recharger } =
        useChargement<AgentResponse[]>(listerAgents, []);
    const { actionEnCours, erreurAction, executer } = useActionLigne();

    const desactiver = (agent: AgentResponse) => {
        if (!window.confirm(`Désactiver l'agent ${agent.prenom} ${agent.nom} ?`)) return;
        void executer(agent.idAgent, async () => {
            await desactiverAgent(agent.idAgent);
            recharger();
        });
    };

    const colonnes: Colonne<AgentResponse>[] = [
        { cle: "matricule", titre: "Matricule" },
        { cle: "nom", titre: "Nom", afficher: (a) => `${a.prenom} ${a.nom}` },
        { cle: "fonction", titre: "Fonction" },
        { cle: "nomService", titre: "Service" },
        { cle: "nomFkt", titre: "FKT d'affectation", afficher: (a) => a.nomFkt ?? "—" },
        { cle: "disponible", titre: "Disponible", afficher: (a) => (a.disponible ? "Oui" : "Non") },
        { cle: "actif", titre: "Statut", afficher: (a) => (a.actif ? "Actif" : "Désactivé") },
        {
            cle: "actions",
            titre: "Actions",
            afficher: (a) => (
                <>
                    <Link to={`/agents/${a.idAgent}/modifier`}>Modifier</Link>
                    {a.actif && (
                        <button
                            type="button"
                            disabled={actionEnCours === a.idAgent}
                            onClick={() => desactiver(a)}
                        >
                            Désactiver
                        </button>
                    )}
                </>
            ),
        },
    ];

    return (
        <section>
            <h1>Liste des agents</h1>
            <Link to="/agents/creer">Créer un agent</Link>

            {erreur && <p role="alert">{erreur.message}</p>}
            {erreurAction && <p role="alert">{erreurAction}</p>}

            <Table
                colonnes={colonnes}
                lignes={agents}
                obtenirCle={(a) => a.idAgent}
                messageVide={chargement ? "Chargement..." : "Aucun agent."}
            />
        </section>
    );
};

export default AgentList;