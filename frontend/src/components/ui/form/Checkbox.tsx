import type { ChampBaseProps } from "../../../types/formulaire";
import { messageDuChamp, proprietesChamp, valeurDuChamp } from "../../../utils/formulaire";
import Champ from "./Champ";
import { useFormContext } from "./FormContext";

const Checkbox = ({ field, label, required = false }: ChampBaseProps) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const message = messageDuChamp(erreur, field);

    return (
        <Champ field={field} label={label} required={required} message={message}>
            <input
                {...proprietesChamp(field, message)}
                type="checkbox"
                required={required}
                checked={valeurDuChamp(champs, field) === "true"}
                onChange={(event) => modifierChamp(field, String(event.target.checked))}
            />
        </Champ>
    );
};

export default Checkbox;