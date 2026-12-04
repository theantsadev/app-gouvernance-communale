import type { ReactNode } from "react";
import "../../assets/css/form-style.css";
import { FormContext } from "../form/FormContext";
import type { FormulaireContexte } from "../form/FormContext";
import type { Formulaire } from "../../types/formulaire";

type FormProps<T extends Record<string, string>> = {
    formulaire: Formulaire<T>;
    libelleBouton: string;
    libelleBoutonEnCours: string;
    children: ReactNode;                   // les sections et leurs champs
    soumissionDesactivee?: boolean;
};

const Form = <T extends Record<string, string>>({
    formulaire, libelleBouton, libelleBoutonEnCours, children, soumissionDesactivee = false,
}: FormProps<T>) => {
    const { champs, erreur, envoiEnCours, modifierChamp, soumettre } = formulaire;
    const contexte: FormulaireContexte = {
        champs,
        erreur,
        modifierChamp: (field, value) => modifierChamp(field as keyof T & string, value),
    };

    return (
        <FormContext value={contexte}>
            <form
                className="form"
                onSubmit={soumissionDesactivee ? (event) => event.preventDefault() : soumettre}
            >
                {/* Erreur générale : celle qui n'est liée à aucun champ */}
                {erreur && !erreur.champ && <p className="form-erreur" role="alert">{erreur.message}</p>}

                {children}

                <button className="form-bouton" type="submit" disabled={envoiEnCours || soumissionDesactivee}>
                    {envoiEnCours ? libelleBoutonEnCours : libelleBouton}
                </button>
            </form>
        </FormContext>
    );
};

export default Form;