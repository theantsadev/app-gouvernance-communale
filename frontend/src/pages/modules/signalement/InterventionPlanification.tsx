import { useParams } from "react-router";
import InterventionPlanificationPage from "../../modules/socle/InterventionPlanificationPage";

const InterventionPlanification = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;

    return (
        <InterventionPlanificationPage
            typeObjet="SIGNALEMENT"
            idObjet={idSignalement}
        />
    );
};

export default InterventionPlanification;