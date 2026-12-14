import { useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router";
import FormEntite from "../../../../components/ui/form/FormEntite";
import { useChargement } from "../../../../hooks/useChargement";
import { listerRisques, listerTypesSignalement, listerUrgences } from "../../../../services/referentielApi";
import { consulterSignalement, qualifierSignalement } from "../../../../services/signalementApi";
import type { OptionResponse } from "../../../../types/referentiel";
import type { SignalementResponse } from "../../../../types/signalement";
import { defEntite, versOptionsSelect } from "../../../../utils/entiteMeta";

type QualificationValeurs = {
    idTypeSignalement: string;
    idUrgence: string;
};

type QualificationFormulaireProps = {
    signalement: SignalementResponse;
    risquesDisponibles: OptionResponse[];
};

// Affichage : formulaire de qualification, d'après la maquette « qualifier »
const QualificationFormulaire = ({ signalement, risquesDisponibles }: QualificationFormulaireProps) => {
    const navigate = useNavigate();
    const [idRisques, setIdRisques] = useState<string[]>(signalement.idRisques);
    const cheminFiche = `/signalements/${signalement.idSignalement}`;

    // Les types proposés dépendent du service du signalement
    const meta = useMemo(() => defEntite<QualificationValeurs>({
        idTypeSignalement: {
            label: "Type de signalement", type: "select", required: true,
            source: async () => versOptionsSelect(await listerTypesSignalement(signalement.idService)),
        },
        idUrgence: {
            label: "Urgence", type: "select", required: true,
            source: async () => versOptionsSelect(await listerUrgences()),
        },
    }), [signalement.idService]);

    const basculerRisque = (idRisque: string) =>
        setIdRisques((courants) => courants.includes(idRisque)
            ? courants.filter((id) => id !== idRisque)
            : [...courants, idRisque]);

    // Intégration : appelle l'API puis revient à la fiche
    const envoyer = async (saisie: QualificationValeurs) => {
        await qualifierSignalement(signalement.idSignalement, {
            idTypeSignalement: saisie.idTypeSignalement,
            idUrgence: saisie.idUrgence,
            idRisques,
        });
        navigate(cheminFiche);
    };

    return (
        <section aria-labelledby="qualification-titre">
            <h1 id="qualification-titre">Qualifier le signalement {signalement.idSignalement}</h1>
            <FormEntite
                meta={meta}
                envoyer={envoyer}
                valeursDepart={{
                    idTypeSignalement: signalement.idTypeSignalement ?? "",
                    idUrgence: signalement.idUrgence ?? "",
                }}
                libelleBouton="Qualifier"
                libelleBoutonEnCours="Enregistrement..."
            >
                <fieldset>
                    <legend>Risques</legend>
                    {risquesDisponibles.length === 0 && <p>Aucun risque disponible.</p>}
                    {risquesDisponibles.map((risque) => (
                        <label key={risque.id}>
                            <input
                                type="checkbox"
                                checked={idRisques.includes(risque.id)}
                                onChange={() => basculerRisque(risque.id)}
                            />
                            {" "}{risque.libelle}
                        </label>
                    ))}
                </fieldset>
                <button type="button" onClick={() => navigate(cheminFiche)}>Annuler</button>
            </FormEntite>
        </section>
    );
};

// Intégration : charge le signalement et les risques avant d'afficher le formulaire
const ChargementQualification = ({ idSignalement }: { idSignalement: string }) => {
    const { donnees: signalement, chargement, erreur } = useChargement<SignalementResponse | null>(
        () => consulterSignalement(idSignalement), null, [idSignalement]);
    const { donnees: risques, chargement: chargementRisques, erreur: erreurRisques } =
        useChargement<OptionResponse[]>(listerRisques, []);

    const erreurChargement = erreur ?? erreurRisques;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementRisques || !signalement) return <p>Chargement...</p>;
    return <QualificationFormulaire signalement={signalement} risquesDisponibles={risques} />;
};

const SignalementQualification = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;
    return <ChargementQualification key={idSignalement} idSignalement={idSignalement} />;
};

export default SignalementQualification;