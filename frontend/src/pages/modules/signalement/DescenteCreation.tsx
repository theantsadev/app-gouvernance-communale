import { useState } from "react";
import { useNavigate } from "react-router";
import type { AgentResponse } from "../../../types/agent";
import type { DescenteRequest, DescenteResponse, OrdreMissionDescenteResponse } from "../../../types/descente";
import { useChargement } from "../../../hooks/useChargement";
import { enregistrerDescente } from "../../../services/descenteApi";
import { listerAgents } from "../../../services/agentApi";
import { listerOrdresMissionVises } from "../../../services/descenteApi";
import { texteVersPoint } from "../../../utils/point";
import DescenteForm from "./DescenteForm";
import type { DescenteSaisie } from "./DescenteForm";

const DescenteCreation = () => {
    const navigate = useNavigate();
    const [descenteEnregistree, setDescenteEnregistree] = useState<DescenteResponse | null>(null);
    const { donnees: agents, chargement: chargementAgents, erreur: erreurAgents } =
        useChargement<AgentResponse[]>(listerAgents, []);
    const { donnees: ordresMission, chargement: chargementOrdres, erreur: erreurOrdres } =
        useChargement<OrdreMissionDescenteResponse[]>(listerOrdresMissionVises, []);

    const envoyer = async (saisie: DescenteSaisie) => {
        const requete: DescenteRequest = {
            type: saisie.type,
            localite: saisie.localite,
            dateDescente: saisie.dateDescente,
            heureArrivee: saisie.heureArrivee || null,
            heureDepart: saisie.heureDepart || null,
            observations: saisie.observations.trim() || null,
            point: texteVersPoint(saisie.point),
            idOrdreMission: saisie.idOrdreMission || null,
            idAgents: saisie.idAgents ? saisie.idAgents.split(",").filter(Boolean) : [],
        };
        setDescenteEnregistree(await enregistrerDescente(requete));
    };

    if (erreurAgents || erreurOrdres) {
        return <p role="alert">{(erreurAgents ?? erreurOrdres)?.message}</p>;
    }
    if (chargementAgents || chargementOrdres) {
        return <p>Chargement...</p>;
    }
    if (descenteEnregistree) {
        return (
            <section className="signalement-page signalement-succes" aria-labelledby="descente-succes-titre">
                <h1 id="descente-succes-titre">Descente enregistrée</h1>
                <p>Numéro de la descente : <strong>{descenteEnregistree.idDescente}</strong></p>
                <button type="button" onClick={() => setDescenteEnregistree(null)}>
                    Enregistrer une autre descente
                </button>
                <button type="button" onClick={() => navigate("/")}>Retour à l’accueil</button>
            </section>
        );
    }

    return (
        <DescenteForm
            envoyer={envoyer}
            annuler={() => navigate("/")}
            ordresMission={ordresMission.map((ordre) => ({
                valeur: ordre.idOrdreMission,
                libelle: `${ordre.idOrdreMission} — ${ordre.destination}`,
            }))}
            agents={agents.map((agent) => ({
                valeur: agent.idAgent,
                libelle: `${agent.nom}${agent.prenom ? ` ${agent.prenom}` : ""}`,
            }))}
        />
    );
};

export default DescenteCreation;
