import { useNavigate, useParams } from "react-router";
import FormEntite from "../../../../components/ui/form/FormEntite";
import { cloturerIntervention } from "../../../../services/interventionApi";
import type { EntiteMeta } from "../../../../types/entiteMeta";
import { aujourdhuiPourInput } from "../../../../utils/date";
import { erreurChamp } from "../../../../utils/formulaire";

type ClotureValeurs = {
    rapport: string;
    coutReel: string;
    dateCloture: string;
};

// Affichage : description des champs de la clôture
const clotureMeta: EntiteMeta<ClotureValeurs> = {
    rapport: { label: "Rapport", type: "textarea", required: true },
    coutReel: { label: "Coût réel", type: "number", required: true },
    dateCloture: { label: "Date de clôture", type: "date", required: true },
};

const Cloture = ({ idIntervention }: { idIntervention: string }) => {
    const navigate = useNavigate();
    const cheminFiche = `/interventions/${idIntervention}`;

    // Intégration : contrôle la saisie, appelle l'API puis revient à la fiche
    const envoyer = async (saisie: ClotureValeurs) => {
        const coutReel = Number(saisie.coutReel);
        if (!Number.isFinite(coutReel) || coutReel < 0) {
            throw erreurChamp("coutReel", "Le coût réel doit être un nombre positif ou nul.");
        }
        if (!saisie.rapport.trim()) {
            throw erreurChamp("rapport", "Le rapport est obligatoire.");
        }

        await cloturerIntervention(idIntervention, {
            rapport: saisie.rapport.trim(),
            coutReel,
            dateCloture: saisie.dateCloture,
        });
        navigate(cheminFiche);
    };

    return (
        <section aria-labelledby="cloture-titre">
            <h1 id="cloture-titre">Clôturer l'intervention {idIntervention}</h1>
            <FormEntite
                meta={clotureMeta}
                envoyer={envoyer}
                valeursDepart={{ dateCloture: aujourdhuiPourInput() }}
                libelleBouton="Clôturer"
                libelleBoutonEnCours="Clôture en cours..."
            >
                <button type="button" onClick={() => navigate(cheminFiche)}>Annuler</button>
            </FormEntite>
        </section>
    );
};

const InterventionCloture = () => {
    const { idIntervention } = useParams();
    if (!idIntervention) return <p role="alert">Intervention introuvable.</p>;
    return <Cloture key={idIntervention} idIntervention={idIntervention} />;
};

export default InterventionCloture;