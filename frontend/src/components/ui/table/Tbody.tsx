import type { Colonne } from "../../../types/colonne";
import Trow from "./Trow";


type TbodyProps<T> = {
    colonnes: Colonne<T>[];
    lignes: T[];
    obtenirCle: (ligne: T, index: number | null) => string;
    messageVide: string;
};

const Tbody = <T,>({ colonnes, lignes, obtenirCle, messageVide }: TbodyProps<T>) => {
    // Aucune ligne : un message sur toute la largeur
    if (lignes.length === 0) {
        return (
            <tbody>
                <tr>
                    <td colSpan={colonnes.length} className="table-vide">{messageVide}</td>
                </tr>
            </tbody>
        );
    }

    return (
        <tbody>
            {lignes.map((ligne, index) => (
                <Trow key={obtenirCle(ligne, index)} colonnes={colonnes} ligne={ligne} index={index} />
            ))}
        </tbody>
    );
};

export default Tbody;