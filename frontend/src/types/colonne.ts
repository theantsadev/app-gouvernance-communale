import type { ReactNode } from "react";

export type Colonne<T> = {
    cle: (keyof T & string) | "actions";  // "actions" = colonne sans attribut, rendue par afficher
    titre: string;
    afficher?: (ligne: T, index: number | null) => ReactNode;
};