import type { Colonne } from "../../../types/colonne";

type TrowProps<T> = {
    colonnes: Colonne<T>[];
    ligne: T;
    index: number |null;
};

const Trow = <T,>({ colonnes, ligne , index }: TrowProps<T>) => (
    <tr>
        {colonnes.map((colonne) => (
            <td key={colonne.cle}>
                {colonne.afficher
                    ? colonne.afficher(ligne,index)
                    : colonne.cle === "actions"
                        ? ""
                        : String(ligne[colonne.cle] ?? "")}
            </td>
        ))}
    </tr>
);

export default Trow;