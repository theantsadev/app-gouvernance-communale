import { useParams } from "react-router";
import VisaPage from "../../modules/socle/VisaPage";

const DescenteVisaFkt = () => {
    const { idDescente } = useParams();
    if (!idDescente) return <p role="alert">Descente introuvable.</p>;

    return (
        <VisaPage
            typeVisa="VISA_FKT_DESCENTE"
            idObjet={idDescente}
            titre="Viser la descente"
            libelleBouton="Viser FKT"
            cheminRetour={`/descentes/${idDescente}`}
        />
    );
};

export default DescenteVisaFkt;