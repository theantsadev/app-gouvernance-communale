import { Link, useLocation, useParams } from "react-router";
import Carte from "../../../components/carte/Carte";
import Fiche from "../../../components/fiche/Fiche";
import PiecesJointes from "../../../components/pieceJointe/PiecesJointes";
import { useChargement } from "../../../hooks/useChargement";
import { listerVisas } from "../../../services/visaApi";
import { consulterSignalement } from "../../../services/signalementApi";
import type { SignalementResponse } from "../../../types/signalement";
import type { VisaResponse } from "../../../types/visa";
import type { SectionFiche } from "../../../types/fiche";
import { formaterDate, formaterDateHeure } from "../../../utils/date";
import { listerDevis } from "../../../services/devisApi";
import type { DevisResponse } from "../../../types/devis";
import { formaterMontant } from "../../../utils/montant";
import { STATUTS } from "../../../utils/statuts";
import type { ReactNode } from "react";

const sectionsSignalement = (visaFkt: VisaResponse | undefined, devisListe: DevisResponse[]): SectionFiche<SignalementResponse>[] => [
    {
        titre: "Réception",
        champs: [
            { cle: "idSignalement", libelle: "Numéro d'arrivée" },
            { cle: "libelleStatut", libelle: "Statut" },
            { cle: "dateReception", libelle: "Date de réception", afficher: (s) => formaterDate(s.dateReception) },
            { cle: "dateLettre", libelle: "Date de la lettre", afficher: (s) => s.dateLettre ? formaterDate(s.dateLettre) : null },
            { cle: "libelleCanal", libelle: "Canal" },
            { cle: "dateCreation", libelle: "Enregistré le", afficher: (s) => formaterDateHeure(s.dateCreation) },
        ],
    },
    {
        titre: "Demande",
        champs: [
            { cle: "objet", libelle: "Objet" },
            { cle: "description", libelle: "Description" },
            {
                cle: "demandeurs",
                libelle: "Demandeurs",
                afficher: (s) => s.demandeurs.length === 0 ? null : (
                    <ul>
                        {s.demandeurs.map((demandeur) => (
                            <li key={demandeur.idPersonne}>
                                {demandeur.prenom} {demandeur.nom}
                                {demandeur.telephone ? ` — ${demandeur.telephone}` : ""}
                            </li>
                        ))}
                    </ul>
                ),
            },
        ],
    },
    {
        titre: "Localisation",
        champs: [
            { cle: "libelleFkt", libelle: "Fokontany" },
            { cle: "quartier", libelle: "Quartier" },
            { cle: "lot", libelle: "Lot" },
            { cle: "point", libelle: "Point", afficher: (s) => s.point ? <Carte point={s.point} hauteur="16rem" /> : null },
        ],
    },
    {
        titre: "Traitement",
        champs: [
            { cle: "libelleService", libelle: "Service" },
            { cle: "libelleTypeSignalement", libelle: "Type de signalement" },
            { cle: "libelleUrgence", libelle: "Urgence" },
            { cle: "libellesRisques", libelle: "Risques", afficher: (s) => s.libellesRisques.length > 0 ? s.libellesRisques.join(", ") : null },
            {
                cle: "visaFkt",
                libelle: "Visa du chef FKT",
                afficher: () => visaFkt
                    ? `${visaFkt.signataireNom}${visaFkt.signataireFonction ? `, ${visaFkt.signataireFonction}` : ""} — ${formaterDateHeure(visaFkt.dateVisa)} (${visaFkt.mode === "PAPIER" ? "papier" : "électronique"})`
                    : "Non visé",
            },
            {
                cle: "devis",
                libelle: "Devis",
                afficher: () => devisListe.length === 0 ? "Aucun devis" : (
                    <ul>
                        {devisListe.map((devis) => (
                            <li key={devis.idDevis}>
                                <Link to={`/devis/${devis.idDevis}`}>Version {devis.version}</Link>
                                {" — "}{devis.libelleStatut}{" — "}{formaterMontant(devis.montantTotal)} Ar
                            </li>
                        ))}
                    </ul>
                ),
            },
        ],
    },
];

type ChargementFicheProps = {
    idSignalement: string;
};

const ChargementFiche = ({ idSignalement }: ChargementFicheProps) => {
    const { donnees: signalement, chargement, erreur } = useChargement(
        () => consulterSignalement(idSignalement), null, [idSignalement]);
    const { donnees: visas, chargement: chargementVisas, erreur: erreurVisas } =
        useChargement<VisaResponse[]>(() => listerVisas("SIGNALEMENT", idSignalement), []);
    const { donnees: devisListe, chargement: chargementDevis, erreur: erreurDevis } =
        useChargement<DevisResponse[]>(() => listerDevis(idSignalement), [], [idSignalement]);


    const location = useLocation();
    const avertissement = location.state?.avertissement;
    const erreurChargement = erreur ?? erreurVisas ?? erreurDevis;

    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementVisas || chargementDevis || !signalement) return <p>Chargement...</p>;

    const visaFkt = visas.find((visa) => visa.typeVisa === "VISA_FKT");
    const chemin = `signalements/${idSignalement}`;
    const peutModifier = signalement.modifiable;
    const peutEtablirDevis = signalement.idStatut === STATUTS.signalement.qualifie;
    const peutPlanifierIntervention = signalement.idStatut === STATUTS.signalement.depenseAutorisee;
    const actions = (
        <>
            {peutModifier && (
                <>
                    {!visaFkt && (
                        <Link className="btn" to={`${chemin}/viser-fkt`}>Viser FKT</Link>
                    )}
                    <Link className="btn" to={`${chemin}/qualifier`}>
                        {signalement.idTypeSignalement ? "Requalifier" : "Qualifier"}
                    </Link>
                </>
            )}
            {peutEtablirDevis && (
                <Link className="btn" to={`${chemin}/devis/creer`}>Établir un devis</Link>
            )}
            {peutPlanifierIntervention && (
                <Link className="btn" to={`interventions/${idSignalement}/planifier`}>Planifier une intervention</Link>
            )}

        </>
    );



    return (
        <>
            {avertissement && <p role="status">{avertissement}</p>}
            <Fiche
                titre={`Signalement ${signalement.idSignalement}`}
                donnees={signalement}
                sections={sectionsSignalement(visaFkt, devisListe)}
                actions={actions}
            />
            <PiecesJointes
                typeObjet="SIGNALEMENT"
                idObjet={signalement.idSignalement}
                categorie="Scan de lettre"
            />
        </>
    );
};

const SignalementFiche = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;
    return <ChargementFiche key={idSignalement} idSignalement={idSignalement} />;
};

export default SignalementFiche;
