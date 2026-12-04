// types/entiteMeta.ts
import type { OptionSelect, TypeChamp } from "./formulaire";

export type ChampMeta = {
    label: string;
    type?: TypeChamp;                                                     // "text" par défaut
    required?: boolean | ((valeurs: Record<string, string>) => boolean);  // une fonction permet "obligatoire si..."
    autoComplete?: string;
    section?: string;  
    visible?: boolean;                         // titre du groupe ; sans section, le champ s'affiche sans cadre
    source?: () => Promise<OptionSelect[]>;    // liste d'un select
};
                                           // true par défaut


// Chaque champ de T doit être décrit : TypeScript refuse un oubli ou un nom inconnu
export type EntiteMeta<T extends Record<string, string>> = { [K in keyof T & string]: ChampMeta };