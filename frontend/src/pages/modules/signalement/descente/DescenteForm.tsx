import { useNavigate, useParams } from "react-router";
import { useChargement } from "../../../../hooks/useChargement";
import { consulterOrdreMission } from "../../../../services/ordreMissionApi";
import { creerDescente } from "../../../../services/descenteApi";
import type { DescenteRequest } from "../../../../types/descente";
import type { OrdreMissionResponse } from "../../../../types/ordreMission";
import { STATUTS } from "../../../../utils/statuts";
import { texteVersPoint } from "../../../../utils/point";
import DescenteFormulaire from "./components/DescenteFormulaire";
import type { DescenteSaisie } from "./components/DescenteFormulaire";

const versRequete = (saisie: DescenteSaisie): DescenteRequest => ({
    idOrdreMission: saisie.idOrdreMission,
    localite: saisie.localite,
    dateDescente: saisie.dateDescente,
    heureArrivee: saisie.heureArrivee || null,
    heureDepart: saisie.heureDepart || null,
    observations: saisie.observations.trim() || null,
    idAgents: saisie.idAgents.split(",").filter(Boolean),
    point: texteVersPoint(saisie.point),
});

const DescenteMissionCreation = ({ idOrdreMission }: { idOrdreMission: string }) => {
    const navigate = useNavigate();
    const { donnees: ordre, chargement, erreur } = useChargement<OrdreMissionResponse | null>(
        () => consulterOrdreMission(idOrdreMission), null, [idOrdreMission]);

    const envoyer = async (requete: DescenteRequest) => {
        const reponse = await creerDescente(requete);
        navigate(`/descentes/${reponse.idDescente}`);
    };

    if (erreur) return <p role="alert">{erreur.message}</p>;
    if (chargement || !ordre) return <p>Chargement...</p>;
    if (ordre.idStatut !== STATUTS.ordreMission.vise) {
        return <p role="alert">La descente ne peut être enregistrée qu'à partir d'un ordre de mission visé.</p>;
    }

    return (
        <DescenteFormulaire
            envoyer={(saisie) => envoyer(versRequete(saisie))}
            annuler={() => navigate(`/ordres-mission/${ordre.idOrdreMission}`)}
            idOrdreMission={ordre.idOrdreMission}
            destinationOrdreMission={ordre.destination}
            agents={ordre.agents}
        />
    );
};

const DescenteForm = () => {
    const { idOrdreMission } = useParams();
    if (!idOrdreMission) return <p role="alert">Ordre de mission introuvable.</p>;
    return <DescenteMissionCreation key={idOrdreMission} idOrdreMission={idOrdreMission} />;
};

export default DescenteForm;
