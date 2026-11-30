// components/form/FormEntite.tsx
import { useFormulaire } from "../../hooks/useFormulaire";
import { useOptions } from "../../hooks/useOptions";
import type { EntiteMeta } from "../../types/entiteMeta";
import { construireSections, valeursInitiales } from "../../utils/entiteMeta";
import Form from "./Form";
import FormChamps from "./FormChamps";

type FormEntiteProps<T extends Record<string, string>> = {
    meta: EntiteMeta<T>;
    envoyer: (saisie: T) => Promise<void>;
    libelleBouton: string;
    libelleBoutonEnCours: string;
    valeursDepart?: Partial<T>;   // valeurs préremplies (modification) ; absent = champs vides
};

const FormEntite = <T extends Record<string, string>>({
    meta, envoyer, libelleBouton, libelleBoutonEnCours, valeursDepart,
}: FormEntiteProps<T>) => {
    const { options } = useOptions(meta);
    const formulaire = useFormulaire({ ...valeursInitiales(meta), ...valeursDepart }, envoyer);

    return (
        <Form formulaire={formulaire} libelleBouton={libelleBouton} libelleBoutonEnCours={libelleBoutonEnCours}>
            <FormChamps sections={construireSections(meta, options)} />
        </Form>
    );
};

export default FormEntite;