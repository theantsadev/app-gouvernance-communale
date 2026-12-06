import { useParams } from "react-router";
import VisaPage from "../../modules/socle/VisaPage";

const SignalementVisaFkt = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;

    return (
        <VisaPage
            typeVisa="VISA_FKT"
            idObjet={idSignalement}
            titre="Viser le signalement"
            libelleBouton="Viser FKT"
            cheminRetour={`/signalements/${idSignalement}`}
        />
    );
};

export default SignalementVisaFkt;