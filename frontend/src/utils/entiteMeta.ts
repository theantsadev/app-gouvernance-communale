// utils/entiteMeta.ts
import type { ChampMeta, EntiteMeta } from "../types/entiteMeta";
import type { ChampConfig, OptionSelect, SectionConfig } from "../types/formulaire";
import type { OptionResponse } from "../types/referentiel";


// Ne fait que typer la méta, avec le vrai type T donné en paramètre
export const defEntite = <T extends Record<string, string>>(meta: EntiteMeta<T>) => meta;

export const champsDe = <T extends Record<string, string>>(meta: EntiteMeta<T>) =>
    Object.entries(meta) as [keyof T & string, ChampMeta][];

// État initial du formulaire : une chaîne vide par champ
export const valeursInitiales = <T extends Record<string, string>>(meta: EntiteMeta<T>): T =>
    Object.fromEntries(champsDe(meta).map(([field]) => [field, ""])) as T;


// Regroupe les champs par section, dans l'ordre où ils sont déclarés
export const grouperParSection = <T extends Record<string, string>>(meta: EntiteMeta<T>) => {
    const sections = new Map<string | undefined, [keyof T & string, ChampMeta][]>();
    for (const entree of champsDe(meta)) {
        const section = entree[1].section;
        sections.set(section, [...(sections.get(section) ?? []), entree]);
    }
    return sections;
};

// Transforme la méta en SectionConfig[] pour FormChamps
export const construireSections = <T extends Record<string, string>>(
    meta: EntiteMeta<T>,
    options: Record<string, OptionSelect[]>,
): SectionConfig<T>[] =>
    [...grouperParSection(meta)].map(([titre, entrees]) => ({
        titre,
        champs: entrees.map(([field, champ]): ChampConfig<T> => ({
            field,
            label: champ.label,
            type: champ.type,
            required: champ.required,
            autoComplete: champ.autoComplete,
            options: options[field],
        })),
    }));



// Intégration : transforme les options de l'API en options de liste déroulante
export const versOptionsSelect = (options: OptionResponse[]): OptionSelect[] =>
    options.map((option) => ({ valeur: option.id, libelle: option.libelle }));