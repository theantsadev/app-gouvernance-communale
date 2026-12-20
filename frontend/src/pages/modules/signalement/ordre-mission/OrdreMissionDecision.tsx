import { useParams } from "react-router";
import { consulterOrdreMission } from "../../../../services/ordreMissionApi";
import { formaterDate } from "../../../../utils/date";
import { STATUTS } from "../../../../utils/statuts";
import DecisionObjet from "../../../../components/metier/decision/DecisionObjet";

const OrdreMissionDecision = () => {
    const { idOrdreMission } = useParams();
    if (!idOrdreMission) return <p role="alert">Ordre de mission introuvable.</p>;

    return (
        <DecisionObjet
            key={idOrdreMission}
            typeDecision="DECISION_ORDRE_MISSION_MAIRE"
            typeObjet="ORDRE_MISSION"
            idObjet={idOrdreMission}
            charger={() => consulterOrdreMission(idOrdreMission)}
            statutAttendu={STATUTS.ordreMission.etabli}
            messageIndisponible="Cet ordre de mission n'attend pas la décision du maire."
            titre="Viser l'ordre de mission"
            libelleBouton="Valider la décision"
            cheminRetour={(ordre) => `/interventions/${ordre.idIntervention}`}
            cheminObjet={(ordre) => `/ordres-mission/${ordre.idOrdreMission}`}
            contexte={(ordre) => (
                <p>
                    Ordre {ordre.idOrdreMission} — destination : <strong>{ordre.destination}</strong>, émis le{" "}
                    {formaterDate(ordre.dateEmission)} — {ordre.agents.length} agent(s).
                </p>
            )}
        />
    );
};

export default OrdreMissionDecision;