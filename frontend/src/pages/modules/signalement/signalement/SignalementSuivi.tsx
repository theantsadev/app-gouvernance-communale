import { Link, useParams } from "react-router";
import "../../../../assets/css/signalement-style.css";
import "../../../../assets/css/fiche-style.css";
import Table from "../../../../components/ui/table/Table";
import { useChargement } from "../../../../hooks/useChargement";
import { listerSuiviSignalement } from "../../../../services/signalementApi";
import type { Colonne } from "../../../../types/colonne";
import type { SignalementSuiviResponse } from "../../../../types/signalement";
import { formaterDateHeure } from "../../../../utils/date";

const colonnes: Colonne<SignalementSuiviResponse>[] = [
    {
        cle: "dateAction",
        titre: "Date",
        afficher: (action) => formaterDateHeure(action.dateAction),
    },
    { cle: "libelleAction", titre: "Étape" },
    {
        cle: "idStatutApres",
        titre: "De → vers",
        afficher: (action) => (
            <>
                {action.libelleStatutAvant ?? "—"} → {action.libelleStatutApres ?? "—"}
            </>
        ),
    },
    { cle: "nomAuteur", titre: "Par" },
    { cle: "motif", titre: "Motif", afficher: (action) => action.motif || "—" },
];

const ChargementSuivi = ({ idSignalement }: { idSignalement: string }) => {
    const { donnees: historique, chargement, erreur } = useChargement<SignalementSuiviResponse[]>(
        () => listerSuiviSignalement(idSignalement),
        [],
        [idSignalement],
    );

    if (erreur) return <p role="alert">{erreur.message}</p>;
    if (chargement) return <p>Chargement du suivi...</p>;

    return (
        <Table
            colonnes={colonnes}
            lignes={historique}
            obtenirCle={(action) => action.idAction}
            messageVide="Aucun historique disponible pour ce signalement."
        />
    );
};

const SignalementSuivi = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;

    return (
        <section className="signalement-page">
            <header className="fiche-entete">
                <div>
                    <h1>Suivi du signalement {idSignalement}</h1>
                    <p>Historique des étapes et des changements de statut.</p>
                </div>
                <Link className="btn" to={`/signalements/${idSignalement}`}>
                    Retour à la fiche
                </Link>
            </header>
            <ChargementSuivi key={idSignalement} idSignalement={idSignalement} />
        </section>
    );
};

export default SignalementSuivi;
