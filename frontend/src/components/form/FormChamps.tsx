import { Fragment, type ComponentType } from "react";
import type { ChampConfig, OptionSelect, SectionConfig, TypeChamp } from "../../types/formulaire";
import { useFormContext } from "./FormContext";
import FormSection from "./FormSection";
import Input from "./Input";
import Select from "./Select";
import Checkbox from "./Checkbox";
import Textarea from "./TextArea";
import ChampCarte from "./ChampCarte";


// Props passées à tous les composants de champ
type ChampProps = {
    field: string;
    label: string;
    required: boolean;
    type?: TypeChamp;
    autoComplete?: string;
    options?: OptionSelect[];
    extra?: ChampConfig<Record<string, string>>["extra"];
};

// Registre : type de champ -> composant. Un nouveau type = une ligne.
const composants: Record<TypeChamp, ComponentType<any>> = {
    text: Input,
    email: Input,
    password: Input,
    tel: Input,
    number: Input,
    date: Input,
    "datetime-local": Input,
    select: Select,
    checkbox: Checkbox,
    textarea: Textarea,
    hidden : Input,
    point: ChampCarte
};

const FormChamps = <T extends Record<string, string>>({ sections }: { sections: SectionConfig<T>[] }) => {
    const { champs: valeurs } = useFormContext();

    const afficherChamp = (champ: ChampConfig<T>) => {
        const required = typeof champ.required === "function" ? champ.required(valeurs) : Boolean(champ.required);
        const Composant = composants[champ.type ?? "text"];
        return <Composant key={champ.field} {...champ} required={required} />;
    };

    return (
        <>
            {sections.map((section, index) => {
                const contenu = section.champs.map(afficherChamp);
                return section.titre
                    ? <FormSection key={section.titre} titre={section.titre}>{contenu}</FormSection>
                    : <Fragment key={index}>{contenu}</Fragment>;
            })}
        </>
    );
};

export default FormChamps;