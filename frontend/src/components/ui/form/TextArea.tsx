import type { ChampBaseProps } from "../../../types/formulaire";
import { messageDuChamp, proprietesChamp, valeurDuChamp } from "../../../utils/formulaire";
import Champ from "./Champ";
import { useFormContext } from "./FormContext";

type TextareaProps = ChampBaseProps & {
    autoComplete?: string;
    extra?: {
        rows?: number;
    };
};
const Textarea = ({ field, label, required = false, autoComplete, extra }: TextareaProps) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const message = messageDuChamp(erreur, field);

    return (
        <Champ field={field} label={label} required={required} message={message}>
            <textarea
                {...proprietesChamp(field, message)}
                autoComplete={autoComplete}
                required={required}
                rows={extra?.rows}
                value={valeurDuChamp(champs, field)}
                onChange={(event) => modifierChamp(field, event.target.value)}
            />
        </Champ>
    );
};

export default Textarea;