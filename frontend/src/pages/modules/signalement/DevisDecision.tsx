import { Link, useParams } from "react-router";
import DevisLignesTable from "../../../components/devis/DevisLignesTable";
import { useChargement } from "../../../hooks/useChargement";
import { consulterDevis } from "../../../services/devisApi";
import type { DevisResponse } from "../../../types/devis";
import { formaterMontant } from "../../../utils/montant";
import { STATUTS } from "../../../utils/statuts";
import DecisionPage from "../socle/DecisionPage";
import { listerDecisions } from "../../../services/decisionApi";
import type { DecisionResponse, TypeDecision } from "../../../types/decision";

type TypeDecisionDevis = Extract<TypeDecision, `DECISION_DEVIS_${string}`>;

type ConfigDecisionDevis = {
    titre: string;
    libelleBouton: string;
    statutAttendu: string;          // statut du devis qui attend cette décision
    messageIndisponible: string;    // affiché si le devis n'attend pas cette décision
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

type ChargementDecisionProps = { idDevis: string; typeDecision: TypeDecisionDevis };

// Intégration : charge le devis, vérifie qu'il attend cette décision, puis affiche le formulaire
const ChargementDecision = ({ idDevis, typeDecision }: ChargementDecisionProps) => {
    // Les deux chargements d'abord : un hook ne peut pas se trouver après un return
    const { donnees: devis, chargement, erreur } = useChargement<DevisResponse | null>(
        () => consulterDevis(idDevis), null, [idDevis]);
    const { donnees: decisions, chargement: chargementDecisions, erreur: erreurDecisions } =
        useChargement<DecisionResponse[]>(() => listerDecisions("DEVIS", idDevis), [], [idDevis]);

    const erreurChargement = erreur ?? erreurDecisions;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementDecisions || !devis) return <p>Chargement...</p>;

    const config = DECISIONS_DEVIS[typeDecision];
    const cheminRetour = `/signalements/${devis.idSignalement}`;

    // Cette décision a déjà été prise : inutile d'afficher le formulaire
    if (decisions.some((decision) => decision.typeDecision === typeDecision)) {
        return (
            <section>
                <p role="alert">Cette décision a déjà été enregistrée.</p>
                <Link to={`/devis/${devis.idDevis}`}>Voir le devis</Link>
            </section>
        );
    }

    // Le devis n'est pas à l'étape qui attend cette décision
    if (devis.idStatut !== config.statutAttendu) {
        return (
            <section>
                <p role="alert">{config.messageIndisponible} Statut actuel : {devis.libelleStatut}.</p>
                <Link to={cheminRetour}>Retour au signalement</Link>
            </section>
        );
    }

    return (
        <DecisionPage
            typeDecision={typeDecision}
            idObjet={devis.idDevis}
            titre={config.titre}
            libelleBouton={config.libelleBouton}
            cheminRetour={cheminRetour}
            contexte={(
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

const DevisDecision = ({ typeDecision }: { typeDecision: TypeDecisionDevis }) => {
    const { idDevis } = useParams();
    if (!idDevis) return <p role="alert">Devis introuvable.</p>;
    return <ChargementDecision key={idDevis} idDevis={idDevis} typeDecision={typeDecision} />;
};

export default DevisDecision;