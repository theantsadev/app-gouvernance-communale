import type { HTMLInputTypeAttribute } from "react";
import type { ChampBaseProps } from "../../types/formulaire";
import { messageDuChamp, proprietesChamp, valeurDuChamp } from "../../utils/formulaire";
import Champ from "./Champ";
import { useFormContext } from "../form/FormContext";

type InputProps = ChampBaseProps & {
    type?: HTMLInputTypeAttribute;         // "text" par défaut
    autoComplete?: string;
    extra?: { min?: string; max?: string; step?: number };
};

const Input = ({ field, label, required = false, type = "text", autoComplete, extra }: InputProps) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const message = messageDuChamp(erreur, field);

    return (
        <Champ field={field} label={label} required={required} message={message}>
            <input
                {...proprietesChamp(field, message)}
                type={type}
                autoComplete={autoComplete}
                required={required}
                value={valeurDuChamp(champs, field)}
                onChange={(event) => modifierChamp(field, event.target.value)}
                min={extra?.min}
                max={extra?.max}
                step={extra?.step}
            />
        </Champ>
    );
};

export default Input;