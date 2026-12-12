import ChampCarte from "../../../components/form/ChampCarte";
import Form from "../../../components/form/Form";
import { useFormContext } from "../../../components/form/FormContext";
import Input from "../../../components/form/Input";
import Select from "../../../components/form/Select";
import Textarea from "../../../components/form/TextArea";
import { useFormulaire } from "../../../hooks/useFormulaire";
import type { OptionSelect } from "../../../types/formulaire";
import { messageDuChamp, proprietesChamp } from "../../../utils/formulaire";
import "../../../assets/css/signalement-style.css";

export type DescenteSaisie = {
    type: string;
    idOrdreMission: string;
    localite: string;
    dateDescente: string;
    heureArrivee: string;
    heureDepart: string;
    observations: string;
    point: string;
    idAgents: string;
};

export type DescenteFormProps = {
    envoyer: (saisie: DescenteSaisie) => Promise<void>;
    annuler: () => void;
    ordresMission: OptionSelect[];
    agents: OptionSelect[];
};

const TypeDescente = () => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const erreurType = erreur?.champ === "type" ? erreur.message : null;

    return (
        <fieldset className="form-section" aria-describedby={erreurType ? "type-erreur" : undefined}>
            <legend>Type de descente <span className="form-obligatoire" aria-hidden="true">*</span></legend>
            <label>
                <input
                    type="radio"
                    name="type"
                    value="MISSION"
                    checked={champs.type === "MISSION"}
                    onChange={(event) => modifierChamp("type", event.target.value)}
                    required
                />
                Mission
            </label>
            <label>
                <input
                    type="radio"
                    name="type"
                    value="CONTROLE"
                    checked={champs.type === "CONTROLE"}
                    onChange={(event) => modifierChamp("type", event.target.value)}
                    required
                />
                Contrôle
            </label>
            {erreurType && <span id="type-erreur" className="form-erreur-champ" role="alert">{erreurType}</span>}
        </fieldset>
    );
};

const AgentsSelection = ({ options }: { options: OptionSelect[] }) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const message = messageDuChamp(erreur, "idAgents");
    const valeurs = champs.idAgents ? champs.idAgents.split(",") : [];

    return (
        <div className="form-champ">
            <label htmlFor="idAgents">Agents participants</label>
            <select
                {...proprietesChamp("idAgents", message)}
                id="idAgents"
                name="idAgents"
                multiple
                size={Math.min(Math.max(options.length, 3), 6)}
                value={valeurs}
                onChange={(event) => modifierChamp(
                    "idAgents",
                    Array.from(event.currentTarget.selectedOptions, (option) => option.value).join(","),
                )}
            >
                {options.map((option) => (
                    <option key={option.valeur} value={option.valeur}>{option.libelle}</option>
                ))}
            </select>
            {message && <span className="form-erreur-champ" role="alert">{message}</span>}
        </div>
    );
};

const DescenteForm = ({ envoyer, annuler, ordresMission, agents }: DescenteFormProps) => {
    const formulaire = useFormulaire<DescenteSaisie>({
        type: "",
        idOrdreMission: "",
        localite: "",
        dateDescente: "",
        heureArrivee: "",
        heureDepart: "",
        observations: "",
        point: "",
        idAgents: "",
    }, envoyer);

    return (
        <section className="signalement-page" aria-labelledby="descente-titre">
            <header className="signalement-entete">
                <h1 id="descente-titre">Enregistrer une descente</h1>
                <p>Renseignez les informations de la mission ou du contrôle sur le terrain.</p>
            </header>
            <div className="signalement-form">
                <Form
                    formulaire={formulaire}
                    libelleBouton="Enregistrer la descente"
                    libelleBoutonEnCours="Enregistrement..."
                >
                    <TypeDescente />
                    {formulaire.champs.type === "MISSION" && (
                        <Select
                            field="idOrdreMission"
                            label="Ordre de mission"
                            options={ordresMission}
                            required
                        />
                    )}
                    <Input field="localite" label="Localité" required />
                    <Input field="dateDescente" label="Date de la descente" type="date" required />
                    <Input field="heureArrivee" label="Heure d'arrivée" type="time" />
                    <Input field="heureDepart" label="Heure de départ" type="time" />
                    <Textarea field="observations" label="Observations" />
                    <ChampCarte field="point" label="Point de la descente" />
                    <AgentsSelection options={agents} />
                    <button className="signalement-annuler" type="button" onClick={annuler}>
                        Retour
                    </button>
                </Form>
            </div>
        </section>
    );
};

export default DescenteForm;
