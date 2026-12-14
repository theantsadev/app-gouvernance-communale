// components/form/FormEntite.tsx
import type { ReactNode } from "react";
import { useFormulaire } from "../../../hooks/useFormulaire";
import { useOptions } from "../../../hooks/useOptions";
import type { EntiteMeta } from "../../../types/entiteMeta";
import { construireSections, valeursInitiales } from "../../../utils/entiteMeta";
import Form from "./Form";
import FormChamps from "./FormChamps";

type FormEntiteProps<T extends Record<string, string>> = {
    meta: EntiteMeta<T>;
    envoyer: (saisie: T) => Promise<void>;
    libelleBouton: string;
    libelleBoutonEnCours: string;
    valeursDepart?: Partial<T>;
    avantChamps?: ReactNode;
    children?: ReactNode;   // valeurs préremplies (modification) ; absent = champs vides
    soumissionDesactivee?: boolean;
};

const FormEntite = <T extends Record<string, string>>({
    meta, envoyer, libelleBouton, libelleBoutonEnCours, valeursDepart, avantChamps, children,
    soumissionDesactivee = false
}: FormEntiteProps<T>) => {
    const { options, erreur } = useOptions(meta);
    const formulaire = useFormulaire({ ...valeursInitiales(meta), ...valeursDepart }, envoyer);

    return (
        <Form
            formulaire={formulaire}
            libelleBouton={libelleBouton}
            libelleBoutonEnCours={libelleBoutonEnCours}
            soumissionDesactivee={soumissionDesactivee}
        >
            {erreur && <p className="form-erreur" role="alert">{erreur.message}</p>}
            {avantChamps}
            <FormChamps sections={construireSections(meta, options)} />
            {children}
        </Form>
    );
};

export default FormEntite;