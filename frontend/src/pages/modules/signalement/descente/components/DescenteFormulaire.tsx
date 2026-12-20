import ChampCarte from "../../../../../components/ui/form/ChampCarte";
import FormEntite from "../../../../../components/ui/form/FormEntite";
import { useFormContext } from "../../../../../components/ui/form/FormContext";
import { defEntite } from "../../../../../utils/entiteMeta";
import { messageDuChamp } from "../../../../../utils/formulaire";
import type { AgentResponse } from "../../../../../types/agent";
import "../../../../../assets/css/signalement-style.css";

export type DescenteSaisie = {
    idOrdreMission: string;
    localite: string;
    dateDescente: string;
    heureArrivee: string;
    heureDepart: string;
    observations: string;
    idAgents: string;
    point: string;
};

export type DescenteFormulaireProps = {
    envoyer: (saisie: DescenteSaisie) => Promise<void>;
    annuler: () => void;
    agents: AgentResponse[];
    idOrdreMission: string;
    destinationOrdreMission: string;
};

const descenteMeta = defEntite<DescenteSaisie>({
    idOrdreMission: { label: "", type: "hidden" },
    localite: { label: "Localité", required: true },
    dateDescente: { label: "Date de la descente", type: "date", required: true },
    heureArrivee: { label: "Heure d'arrivée", type: "time" },
    heureDepart: { label: "Heure de départ", type: "time" },
    observations: { label: "Observations", type: "textarea" },
    idAgents: { label: "", type: "hidden" },
    point: { label: "", type: "hidden" },
});

const AgentsSelection = ({ agents }: { agents: AgentResponse[] }) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const message = messageDuChamp(erreur, "idAgents");
    const valeurs = champs.idAgents ? champs.idAgents.split(",") : [];

    return (
        <fieldset className="form-champ" aria-describedby={message ? "idAgents-erreur" : undefined}>
            <legend>Agents présents</legend>
            {agents.length === 0 && <p>Aucun agent n'est affecté à cette intervention.</p>}
            {agents.map((agent, index) => (
                <label key={agent.idAgent}>
                    <input
                        type="checkbox"
                        name="idAgents"
                        value={agent.idAgent}
                        required={valeurs.length === 0 && index === 0}
                        checked={valeurs.includes(agent.idAgent)}
                        onChange={(event) => modifierChamp(
                            "idAgents",
                            event.target.checked
                                ? [...valeurs, agent.idAgent].join(",")
                                : valeurs.filter((idAgent) => idAgent !== agent.idAgent).join(","),
                        )}
                    />
                    {" "}{agent.prenom} {agent.nom}
                </label>
            ))}
            {message && <span id="idAgents-erreur" className="form-erreur-champ" role="alert">{message}</span>}
        </fieldset>
    );
};

const DescenteFormulaire = ({
    envoyer,
    annuler,
    agents,
    idOrdreMission,
    destinationOrdreMission,
}: DescenteFormulaireProps) => (
    <section className="signalement-page" aria-labelledby="descente-titre">
        <header className="signalement-entete">
            <h1 id="descente-titre">Enregistrer une descente — ordre de mission {idOrdreMission}</h1>
            <p>Renseignez les informations de la descente de mission.</p>
        </header>
        <div className="signalement-form">
            <p><strong>Type :</strong> Mission (non modifiable)</p>
            <p><strong>Ordre de mission :</strong> {idOrdreMission} — {destinationOrdreMission}</p>
            <FormEntite
                meta={descenteMeta}
                envoyer={envoyer}
                valeursDepart={{
                    idOrdreMission,
                    idAgents: agents.map((agent) => agent.idAgent).join(","),
                }}
                libelleBouton="Enregistrer la descente"
                libelleBoutonEnCours="Enregistrement..."
                soumissionDesactivee={agents.length === 0}
            >
                <AgentsSelection agents={agents} />
                <ChampCarte field="point" label="Point de la descente" />
                <button className="signalement-annuler" type="button" onClick={annuler}>
                    Annuler
                </button>
            </FormEntite>
        </div>
    </section>
);

export default DescenteFormulaire;
