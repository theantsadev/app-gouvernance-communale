import { useEffect, useRef, useState, type ChangeEvent } from "react";
import { TAILLE_MAX_PIECE_JOINTE, formaterTaille } from "../../../utils/fichier";
import Champ from "./Champ";

type ChampFichierProps = {
    field: string;
    label: string;
    required?: boolean;
    accept?: string;                      // ex. ".pdf,.jpg,.png"
    tailleMax?: number;                   // en octets
    fichier: File | null;                 // valeur gérée par la page
    onChange: (fichier: File | null) => void;
    message?: string;                     // erreur venant de l'API
};

// Affichage : champ de choix de fichier, avec contrôle de taille avant l'envoi
const ChampFichier = ({
    field, label, required = false, accept, tailleMax = TAILLE_MAX_PIECE_JOINTE, fichier, onChange, message,
}: ChampFichierProps) => {
    const reference = useRef<HTMLInputElement>(null);
    const [erreurLocale, setErreurLocale] = useState<string | undefined>();

    // Vide le champ quand la page remet le fichier à null (après un envoi réussi)
    useEffect(() => {
        if (!fichier && reference.current) reference.current.value = "";
    }, [fichier]);

    const choisir = (event: ChangeEvent<HTMLInputElement>) => {
        const choisi = event.target.files?.[0] ?? null;
        if (choisi && choisi.size > tailleMax) {
            setErreurLocale(`Le fichier dépasse ${formaterTaille(tailleMax)}.`);
            onChange(null);
            return;
        }
        setErreurLocale(undefined);
        onChange(choisi);
    };

    return (
        <Champ field={field} label={label} required={required} message={erreurLocale ?? message}>
            <input
                ref={reference}
                id={field}
                name={field}
                type="file"
                accept={accept}
                required={required && !fichier}
                onChange={choisir}
            />
            {fichier && <p>{fichier.name} ({formaterTaille(fichier.size)})</p>}
        </Champ>
    );
};

export default ChampFichier;