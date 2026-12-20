import { useMemo } from "react";
import { messageDuChamp, valeurDuChamp } from "../../../utils/formulaire";
import { pointVersTexte, texteVersPoint } from "../../../utils/point";
import Carte from "../carte/Carte";
import { useFormContext } from "./FormContext";

type ChampCarteProps = {
    field: string;
    label: string;
};

const ChampCarte = ({ field, label }: ChampCarteProps) => {
    const { champs, erreur, modifierChamp } = useFormContext();
    const valeur = valeurDuChamp(champs, field);
    const point = useMemo(() => texteVersPoint(valeur), [valeur]);
    const message = messageDuChamp(erreur, field);

    return (
        <fieldset>
            <legend>{label}</legend>
            <Carte
                point={point}
                onChange={(nouveau) => modifierChamp(field, pointVersTexte(nouveau))}
            />
            {point ? (
                <>
                    <p>Latitude {point.latitude.toFixed(6)}, longitude {point.longitude.toFixed(6)}</p>
                    <button type="button" onClick={() => modifierChamp(field, "")}>Retirer le point</button>
                </>
            ) : (
                <p>Cliquez sur la carte pour placer le point.</p>
            )}
            {message && <p className="form-erreur-champ" role="alert">{message}</p>}
        </fieldset>
    );
};

export default ChampCarte;
