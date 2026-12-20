import { useState } from "react";
import { useNavigate } from "react-router";
import FormEntite from "../../../../../components/ui/form/FormEntite";
import { creerPlanification } from "../../../../../services/interventionApi";
import type { EntiteMeta } from "../../../../../types/entiteMeta";
import type { PlanificationRequest } from "../../../../../types/intervention";
import AgentsSelection from "../../../socle/agent/components/AgentsSelection";
import type { AgentResponse } from "../../../../../types/agent";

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

type PlanificationFormulaireProps = {
    idObjet: string,
    typeObjet: string
}


const PlanificationFormulaire = ({ idObjet, typeObjet }: PlanificationFormulaireProps) => {
    const navigate = useNavigate();
    const [agents, setAgents] = useState<AgentResponse[]>([]);

    const envoyer = async (saisie: PlanificationValeurs) => {
        const planification = await creerPlanification(versPlanificationRequest(saisie, agents));
        navigate(`/interventions/${planification.idIntervention}`);
    };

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

export default PlanificationFormulaire;
