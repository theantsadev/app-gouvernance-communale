import type { ModeSaisie } from "../../../types/saisie";
import { TYPES_PIECE_JOINTE } from "../../../utils/fichier";
import { messageDuChamp } from "../../../utils/formulaire";
import ChampFichier from "../../ui/form/ChampFichier";
import { useFormContext } from "../../ui/form/FormContext";

type ChampModeEtScanProps = {
    mode: ModeSaisie | "";
    onModeChange: (mode: ModeSaisie) => void;
    fichier: File | null;
    onFichierChange: (fichier: File | null) => void;
    libelleFichier: string;
};

// Affichage : choix papier ou électronique, avec scan obligatoire si papier
const ChampModeEtScan = ({ mode, onModeChange, fichier, onFichierChange, libelleFichier }: ChampModeEtScanProps) => {
    const { erreur } = useFormContext();
    const messageMode = messageDuChamp(erreur, "mode");

    return (
        <>
            <fieldset>
                <legend>Mode <span aria-hidden="true">*</span></legend>
                <label>
                    <input type="radio" name="mode" value="PAPIER" required
                        checked={mode === "PAPIER"} onChange={() => onModeChange("PAPIER")} />
                    {" "}Papier
                </label>
                <label>
                    <input type="radio" name="mode" value="ELECTRONIQUE" required
                        checked={mode === "ELECTRONIQUE"} onChange={() => onModeChange("ELECTRONIQUE")} />
                    {" "}Électronique
                </label>
                {messageMode && <p className="form-erreur-champ" role="alert">{messageMode}</p>}
            </fieldset>

            {mode === "PAPIER" && (
                <ChampFichier
                    field="fichier"
                    label={libelleFichier}
                    required
                    accept={TYPES_PIECE_JOINTE}
                    fichier={fichier}
                    onChange={onFichierChange}
                    message={messageDuChamp(erreur, "fichier")}
                />
            )}
        </>
    );
};

export default ChampModeEtScan;