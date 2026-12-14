import type { ReactNode } from "react";
import { Link } from "react-router";
import { useChargement } from "../../../hooks/useChargement";
import { listerDecisions } from "../../../services/decisionApi";
import type { DecisionResponse, TypeDecision } from "../../../types/decision";
import DecisionFormulaire from "./DecisionFormulaire";

type ObjetDecide = { idStatut: string; libelleStatut: string };

type DecisionObjetProps<T extends ObjetDecide> = {
    typeDecision: TypeDecision;
    typeObjet: string;                       // ex. "DEVIS", "ORDRE_MISSION"
    idObjet: string;
    charger: () => Promise<T>;               // chargement de l'objet décidé
    statutAttendu: string;                   // statut de l'objet qui attend cette décision
    messageIndisponible: string;             // affiché si l'objet n'attend pas cette décision
    titre: string;
    libelleBouton: string;
    cheminRetour: (objet: T) => string;      // page où revenir, après la décision ou en annulant
    cheminObjet: (objet: T) => string;       // lien « Voir » quand la décision est déjà prise
    contexte: (objet: T) => ReactNode;       // résumé de ce qui est décidé, affiché au décideur
};

// Intégration : charge l'objet et ses décisions, applique les gardes, puis affiche le formulaire de décision
const DecisionObjet = <T extends ObjetDecide>({
    typeDecision, typeObjet, idObjet, charger, statutAttendu, messageIndisponible,
    titre, libelleBouton, cheminRetour, cheminObjet, contexte,
}: DecisionObjetProps<T>) => {
    // Les deux chargements d'abord : un hook ne peut pas se trouver après un return
    const { donnees: objet, chargement, erreur } = useChargement<T | null>(charger, null, [idObjet]);
    const { donnees: decisions, chargement: chargementDecisions, erreur: erreurDecisions } =
        useChargement<DecisionResponse[]>(() => listerDecisions(typeObjet, idObjet), [], [idObjet]);

    const erreurChargement = erreur ?? erreurDecisions;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementDecisions || !objet) return <p>Chargement...</p>;

    // Cette décision a déjà été prise : inutile d'afficher le formulaire
    if (decisions.some((decision) => decision.typeDecision === typeDecision)) {
        return (
            <section>
                <p role="alert">Cette décision a déjà été enregistrée.</p>
                <Link to={cheminObjet(objet)}>Voir la fiche</Link>
            </section>
        );
    }

    // L'objet n'est pas à l'étape qui attend cette décision
    if (objet.idStatut !== statutAttendu) {
        return (
            <section>
                <p role="alert">{messageIndisponible} Statut actuel : {objet.libelleStatut}.</p>
                <Link to={cheminRetour(objet)}>Retour</Link>
            </section>
        );
    }

    return (
        <DecisionFormulaire
            typeDecision={typeDecision}
            idObjet={idObjet}
            titre={titre}
            libelleBouton={libelleBouton}
            cheminRetour={cheminRetour(objet)}
            contexte={contexte(objet)}
        />
    );
};

export default DecisionObjet;