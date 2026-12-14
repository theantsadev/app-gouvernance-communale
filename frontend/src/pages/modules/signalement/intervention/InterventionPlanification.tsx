import { useParams } from "react-router";
import PlanificationFormulaire from "./components/PlanificationFormulaire";

const InterventionPlanification = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;

    return (
        <PlanificationFormulaire
            typeObjet="SIGNALEMENT"
            idObjet={idSignalement}
        />
    );
};

export default InterventionPlanification;