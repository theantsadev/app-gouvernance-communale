import { useParams } from "react-router";
import VisaFormulaire from "../../../../components/metier/visa/VisaFormulaire";

const SignalementVisaFkt = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;

    return (
        <VisaFormulaire
            typeVisa="VISA_FKT"
            idObjet={idSignalement}
            titre="Viser le signalement"
            libelleBouton="Viser FKT"
            cheminRetour={`/signalements/${idSignalement}`}
        />
    );
};

export default SignalementVisaFkt;