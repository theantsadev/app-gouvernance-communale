import { useParams } from "react-router";
import VisaFormulaire from "../../../../components/metier/visa/VisaFormulaire";

const OrdreMissionVisaMaire = () => {
    const { idOrdreMission } = useParams();
    if (!idOrdreMission) return <p role="alert">Ordre de mission introuvable.</p>;

    return (
        <VisaFormulaire
            typeVisa="VISA_MAIRE_ORDRE_MISSION"
            idObjet={idOrdreMission}
            titre="Viser l'ordre de mission"
            libelleBouton="Viser Maire"
            cheminRetour={`/ordres-mission/${idOrdreMission}`}
        />
    );
};

export default OrdreMissionVisaMaire;