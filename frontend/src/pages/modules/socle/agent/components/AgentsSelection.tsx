import { useChargement } from "../../../../../hooks/useChargement";
import Table from "../../../../../components/ui/table/Table";
import type { Colonne } from "../../../../../types/colonne";
import {useEffect, useState } from "react";

import FormSection from "../../../../../components/ui/form/FormSection";
import type { AgentResponse } from "../../../../../types/agent";
import { rechercherAgents } from "../../../../../services/agentApi";

type AgentsSelectionProps = {
    agents: AgentResponse[];
    modifierAgents: (agents: AgentResponse[]) => void;
};



const colonnes: Colonne<AgentResponse>[] = [
    {
        cle: "nom",
        titre: "Nom",
    },
    {
        cle: "prenom",
        titre: "Prénom"
    },
    {
        cle: "telephone",
        titre: "Téléphone"
    }

];

const AgentsSelection = ({
    agents,
    modifierAgents,
}: AgentsSelectionProps) => {


    const colonneActionRetirer: Colonne<AgentResponse> = {
        cle: "actions",
        titre: "Actions",
        afficher: (_, index) => (
            <button
                type="button"
                onClick={() => index !== null && retirerAgent(index)}
                className="btn btn-danger"
            >
                Retirer
            </button>
        ),
    };

    const colonneActionAjouter: Colonne<AgentResponse> = {
        cle: "actions",
        titre: "Actions",
        afficher: (agent: AgentResponse) => (
            <button
                type="button"
                onClick={() => ajouterAgentExistant(agent)}
                className="btn btn-danger"
            >
                Ajouter
            </button>
        ),
    };


    const [recherche, setRecherche] = useState("");
    const [rechercheDifferee, setRechercheDifferee] = useState("");
    const [erreurAjout, setErreurAjout] = useState<string | null>(null);

    useEffect(() => {
        const terme = recherche.trim();
        const temporisateur = window.setTimeout(
            () => setRechercheDifferee(terme.length >= 2 ? terme : ""),
            300,
        );
        return () => window.clearTimeout(temporisateur);
    }, [recherche]);

    const { donnees: resultats, chargement, erreur } =
        useChargement<AgentResponse[]>(
            () => rechercheDifferee
                ? rechercherAgents(rechercheDifferee)
                : Promise.resolve([]),
            [],
            [rechercheDifferee],
        );

    const ajouterAgentExistant = (agent: AgentResponse) => {
        if (agents.some((agentSelectionne) => agentSelectionne.idAgent === agent.idAgent)) {
            setErreurAjout("Cet agent est déjà ajouté.");
            return;
        }

        modifierAgents([...agents, agent]);
        setRecherche("");
        setErreurAjout(null);
    };



    const retirerAgent = (indexARetirer: number) => {
        modifierAgents(agents.filter((_, index) => index !== indexARetirer));
        setErreurAjout(null);
    };


    return (
        <FormSection titre="Agents">
            <p className="signalement-aide">Facultatif : sélectionnez une agent existante ou ajoutez-en une.</p>

            <label className="form-champ">
                <span>Rechercher par nom ou téléphone</span>
                <input
                    type="search"
                    value={recherche}
                    onChange={(event) => setRecherche(event.target.value)}
                    autoComplete="off"
                />
            </label>

            {recherche.trim().length > 0 && recherche.trim().length < 2 && (
                <p>Saisissez au moins deux caractères.</p>
            )}
            {rechercheDifferee === recherche.trim() && erreur && (
                <p className="form-erreur" role="alert">{erreur.message}</p>
            )}
            {recherche.trim().length >= 2 && (rechercheDifferee !== recherche.trim() || chargement) && (
                <p>Recherche en cours...</p>
            )}
            {recherche.trim().length >= 2 && rechercheDifferee === recherche.trim()
                && !chargement && !erreur && resultats.length === 0 && (
                <p>Aucun agent trouvé.</p>
            )}

            {recherche.trim().length >= 2 && rechercheDifferee === recherche.trim()
                && !chargement && !erreur && resultats.length > 0 && (
                <Table colonnes={[...colonnes, colonneActionAjouter]} lignes={resultats} obtenirCle={(agent, index) => agent.idAgent ?? `${agent.nom}-${index}`} />
            )}



            {erreurAjout && <p className="form-erreur-champ" role="alert">{erreurAjout}</p>}
            {agents.length > 0 && (
                <Table colonnes={[...colonnes, colonneActionRetirer]} lignes={agents} obtenirCle={(agent, index) => agent.idAgent ?? `${agent.nom}-${index}`} />

            )}
        </FormSection>
    );
};

export default AgentsSelection;

