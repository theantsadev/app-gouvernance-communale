import { useEffect, type ReactNode } from "react";
import { createPortal } from "react-dom";
import "../../../assets/css/popup-style.css";

type PopupProps = {
    titre: string;
    onFermer: () => void;
    children: ReactNode;
};

// Affichage : fenêtre modale fermable, rendue hors du formulaire parent (portail)
const Popup = ({ titre, onFermer, children }: PopupProps) => {
    // Échap ferme la fenêtre
    useEffect(() => {
        const surTouche = (event: KeyboardEvent) => {
            if (event.key === "Escape") onFermer();
        };
        document.addEventListener("keydown", surTouche);
        return () => document.removeEventListener("keydown", surTouche);
    }, [onFermer]);

    return createPortal(
        // Les événements d'un portail remontent dans l'arbre React : on arrête ici le submit,
        // sinon la soumission du popup déclencherait aussi celle du formulaire parent.
        <div className="popup-fond" onClick={onFermer} onSubmit={(event) => event.stopPropagation()}>
            <div
                className="popup"
                role="dialog"
                aria-modal="true"
                aria-label={titre}
                onClick={(event) => event.stopPropagation()}
            >
                <h2>{titre}</h2>
                {children}
                <button type="button" onClick={onFermer}>Annuler</button>
            </div>
        </div>,
        document.body,
    );
};

export default Popup;