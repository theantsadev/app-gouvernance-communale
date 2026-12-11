import { useState } from "react";
import { useNavigate } from "react-router";
import FormEntite from "../../../components/form/FormEntite";
import { creerPlanification } from "../../../services/interventionApi";
import type { EntiteMeta } from "../../../types/entiteMeta";
import type { PlanificationRequest, PlanificationResponse } from "../../../types/intervention";
import AgentsSelection from "../signalement/AgentsSelection";
import type { AgentResponse } from "../../../types/agent";

type PlanificationValeurs = {
    idObjet: string;
    typeObjet: string;
    datePrevue: string;
};


const planificationMeta: EntiteMeta<PlanificationValeurs> = {
    datePrevue: {
        label: "Date prévue",
        type: "date",
        required: true
    },
    idObjet: {
        label: "",
        type: "hidden",
    },
    typeObjet: {
        label: "",
        type: "hidden",
    }
};



const versPlanificationRequest = (
    saisie: PlanificationValeurs,
    agents: AgentResponse[],
): PlanificationRequest => ({
    idObjet: saisie.idObjet,
    typeObjet: saisie.typeObjet,
    datePrevue: saisie.datePrevue,
    agentIds: agents.map((agent) => agent.idAgent)
});

type CreationTerminee = {
    planification: PlanificationResponse;

};

type InterventionPlanificationProps = {
    idObjet: string,
    typeObjet: string
}


const InterventionPlanificationPage = ({ idObjet, typeObjet }: InterventionPlanificationProps) => {
    const navigate = useNavigate();
    const [agents, setAgents] = useState<AgentResponse[]>([]);
    const [creationTerminee, setCreationTerminee] = useState<CreationTerminee | null>(null);

    const envoyer = async (saisie: PlanificationValeurs) => {
        console.log(saisie.idObjet);
        const planification = await creerPlanification(versPlanificationRequest(saisie, agents));


        setCreationTerminee({ planification });
    };

    const reinitialiser = () => {
        setCreationTerminee(null);
        setAgents([]);

    };

    if (creationTerminee) {
        return (
            <section className="planification-page planification-succes" aria-labelledby="planification-succes-titre">
                <h1 id="planification-succes-titre">Planification enregistré</h1>
                <p>
                    Numéro d’arrivée : <strong>{creationTerminee.planification.idIntervention}</strong>
                </p>
                <p>Statut : Reçu</p>
                <button className="planification-annuler" type="button" onClick={reinitialiser}>
                    Créer une autre planification
                </button>
            </section>
        );
    }

    return (
        <section className="planification-page" aria-labelledby="planification-titre">
            <header className="planification-entete">
                <h1 id="planification-titre">Planifier une intervention du {typeObjet.toLowerCase()} {idObjet}</h1>
            </header>

            <div className="planification-form">
                <FormEntite
                    meta={planificationMeta}
                    envoyer={envoyer}
                    libelleBouton="Etablir la planification"
                    libelleBoutonEnCours="Etablissement..."
                    valeursDepart={{ idObjet: idObjet, typeObjet: typeObjet }}
                    avantChamps={
                        <AgentsSelection
                            agents={agents}
                            modifierAgents={setAgents}
                        />
                    }
                >

                    <button className="planification-annuler" type="button" onClick={() => navigate("/")}>
                        Annuler
                    </button>
                </FormEntite>
            </div>
        </section>
    );
};

export default InterventionPlanificationPage;
