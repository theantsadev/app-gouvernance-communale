import type { ChampBaseProps, OptionSelect } from "../../types/formulaire";
import { messageDuChamp, proprietesChamp, valeurDuChamp } from "../../utils/formulaire";
import Champ from "./Champ";
import { useFormContext } from "../form/FormContext";

type SelectProps = ChampBaseProps & {
    options: OptionSelect[];
    placeholder?: string;                  // texte de l'option vide
};

const Select = ({ field, label, required = false, options = [] as OptionSelect[], placeholder = "— Choisir —" }: SelectProps) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const message = messageDuChamp(erreur, field);

    return (
        <Champ field={field} label={label} required={required} message={message}>
            <select
                {...proprietesChamp(field, message)}
                required={required}
                value={valeurDuChamp(champs, field)}
                onChange={(event) => modifierChamp(field, event.target.value)}
            >
                <option value="">{placeholder}</option>
                {options.map((option) => (
                    <option key={option.valeur} value={option.valeur}>{option.libelle}</option>
                ))}
            </select>
        </Champ>
    );
};

export default Select;