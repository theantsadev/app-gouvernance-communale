import type { FormEvent } from "react";
import type { ApiError } from "./api";

export type OptionSelect = { valeur: string; libelle: string };

// Props communes à tous les champs : les valeurs, l'erreur et modifierChamp viennent du contexte
export type ChampBaseProps = {
    field: string;                         // id, name, et correspondance avec erreur.champ
    label: string;
    required?: boolean;
};

// Ce que retourne useFormulaire : l'état et les actions d'un formulaire
export type Formulaire<T extends Record<string, string>> = {
    champs: T;
    erreur: ApiError | null;
    envoiEnCours: boolean;
    modifierChamp: (nom: keyof T & string, valeur: string) => void;
    soumettre: (event: FormEvent<HTMLFormElement>) => Promise<void>;
};

export type TypeChamp =
    | "text" | "email" | "password" | "tel" | "select"
    | "date" | "datetime-local" | "time" | "number" | "checkbox" | "textarea" | "hidden" | "point";

export type ChampConfig<T extends Record<string, string>> = {
    field: keyof T & string;
    label: string;
    type?: TypeChamp;                                                    // "text" par défaut
    required?: boolean | ((valeurs: Record<string, string>) => boolean); // une fonction permet "obligatoire si..."
    autoComplete?: string;
    options?: OptionSelect[];
    extra?: { min?: string; max?: string; step?: number; rows?: number };                                        // pour type "select"
};

export type SectionConfig<T extends Record<string, string>> = {
    titre?: string;                       // sans titre : les champs s'affichent sans cadre
    champs: ChampConfig<T>[];
};

