import type { ReactNode } from "react";

export type ChampFiche<T> =
    | { cle: keyof T & string; libelle: string; afficher?: (donnees: T) => ReactNode }
    | { cle: string; libelle: string; afficher: (donnees: T) => ReactNode };

export type SectionFiche<T> = {
    titre?: string;
    champs: ChampFiche<T>[];
};
