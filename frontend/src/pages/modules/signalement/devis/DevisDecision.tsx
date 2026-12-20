import { useParams } from "react-router";
import DevisLignesTable from "./components/DevisLignesTable";
import { consulterDevis } from "../../../../services/devisApi";
import type { TypeDecision } from "../../../../types/decision";
import { formaterMontant } from "../../../../utils/montant";
import { STATUTS } from "../../../../utils/statuts";
import DecisionObjet from "../../../../components/metier/decision/DecisionObjet";

type TypeDecisionDevis = Extract<TypeDecision, `DECISION_DEVIS_${string}`>;

type ConfigDecisionDevis = {
    titre: string;
    libelleBouton: string;
    statutAttendu: string;
    messageIndisponible: string;
};

// Affichage : une configuration par décision sur un devis. Une nouvelle décision = une entrée ici.
const DECISIONS_DEVIS: Record<TypeDecisionDevis, ConfigDecisionDevis> = {
    DECISION_DEVIS_MAIRE: {
        titre: "Valider le devis",
        libelleBouton: "Valider la décision",
        statutAttendu: STATUTS.devis.soumisAuMaire,
        messageIndisponible: "Ce devis n'attend pas la décision du maire.",
    },
    DECISION_DEVIS_FINANCE: {
        titre: "Décision de la Finance",
        libelleBouton: "Valider la décision",
        statutAttendu: STATUTS.devis.valide,
        messageIndisponible: "Ce devis doit d'abord être validé par le maire.",
    },
};

const DevisDecision = ({ typeDecision }: { typeDecision: TypeDecisionDevis }) => {
    const { idDevis } = useParams();
    if (!idDevis) return <p role="alert">Devis introuvable.</p>;

    return (
        <DecisionObjet
            key={idDevis}
            typeDecision={typeDecision}
            typeObjet="DEVIS"
            idObjet={idDevis}
            charger={() => consulterDevis(idDevis)}
            {...DECISIONS_DEVIS[typeDecision]}
            cheminRetour={(devis) => `/signalements/${devis.idSignalement}`}
            cheminObjet={(devis) => `/devis/${devis.idDevis}`}
            contexte={(devis) => (
                <>
                    <p>
                        Devis version {devis.version} du signalement {devis.idSignalement} — montant total :{" "}
                        <strong>{formaterMontant(devis.montantTotal)} Ar</strong>
                    </p>
                    <DevisLignesTable lignes={devis.lignes} />
                </>
            )}
        />
    );
};

export default DevisDecision;