import { Link, useParams } from "react-router";
import Carte from "../../../../components/ui/carte/Carte";
import Fiche from "../../../../components/ui/fiche/Fiche";
import PiecesJointes from "../../../../components/metier/piece-jointe/PiecesJointes";
import VisaListe from "../../../../components/metier/visa/VisaListe";
import { useChargement } from "../../../../hooks/useChargement";
import { listerVisas } from "../../../../services/visaApi";
import { consulterDescente } from "../../../../services/descenteApi";
import type { VisaResponse } from "../../../../types/visa";
import type { DescenteResponse } from "../../../../types/descente";
import type { SectionFiche } from "../../../../types/fiche";
import { formaterDate } from "../../../../utils/date";



// Affichage : description de la fiche descente.
const sectionsDescente = (visas: VisaResponse[]): SectionFiche<DescenteResponse>[] => [
    {
        titre: "Descente",
        champs: [
            { cle: "idDescente", libelle: "Numéro" },
            {
                cle: "type",
                libelle: "Type",
                afficher: (d) => d.type === "MISSION" ? "Mission" : "Contrôle",
            },
            { cle: "dateDescente", libelle: "Date de la descente", afficher: (d) => formaterDate(d.dateDescente) },
            { cle: "localite", libelle: "Localité" },
            {
                cle: "idIntervention",
                libelle: "Intervention",
                afficher: (d) => <Link to={`/interventions/${d.idIntervention}`}>{d.idIntervention}</Link>,
            },
            {
                cle: "idOrdreMission",
                libelle: "Ordre de mission",
                afficher: (d) => <Link to={`/ordres-mission/${d.idOrdreMission}`}>{d.idOrdreMission}</Link>,
            },
        ],
    },
    {
        titre: "Déroulement",
        champs: [
            {
                cle: "heureArrivee",
                libelle: "Heure d'arrivée",
                afficher: (d) => d.heureArrivee ? d.heureArrivee.slice(0, 5) : null,
            },
            {
                cle: "heureDepart",
                libelle: "Heure de départ",
                afficher: (d) => d.heureDepart ? d.heureDepart.slice(0, 5) : null,
            },
            { cle: "observations", libelle: "Observations" },
        ],
    },
    {
        titre: "Agents",
        champs: [
            {
                cle: "agents",
                libelle: "Agents présents",
                afficher: (d) => d.agents.length === 0 ? "Aucun agent" : (
                    <ul>
                        {d.agents.map((agent) => (
                            <li key={agent.idAgent}>{agent.prenom} {agent.nom}</li>
                        ))}
                    </ul>
                ),
            },
        ],
    },
    {
        titre: "Localisation",
        champs: [
            {
                cle: "point",
                libelle: "Point",
                afficher: (d) => d.point ? <Carte point={d.point} hauteur="16rem" /> : null,
            },
        ],
    },
    {
        titre: "Visas",
        champs: [
            {
                cle: "visas",
                libelle: "Visas enregistrés",
                afficher: () => <VisaListe visas={visas} />,
            },
        ],
    },
];

// Intégration : charge la descente et ses visas avant d'afficher la fiche.
const ChargementFiche = ({ idDescente }: { idDescente: string }) => {
    const { donnees: descente, chargement, erreur } = useChargement<DescenteResponse | null>(
        () => consulterDescente(idDescente), null, [idDescente]);
    const { donnees: visas, chargement: chargementVisa, erreur: erreurVisa } =
        useChargement<VisaResponse[]>(() => listerVisas("DESCENTE", idDescente), [], [idDescente]);

    const erreurChargement = erreur ?? erreurVisa;
    if (erreurChargement) return <p role="alert">{erreurChargement.message}</p>;
    if (chargement || chargementVisa || !descente) return <p>Chargement...</p>;
    const visaFkt = visas.some(
        (visa) => visa.typeVisa === "VISA_FKT_DESCENTE");
    const actions = (
        <>
            {descente.idOrdreMission && (
                <Link className="btn" to={`/ordres-mission/${descente.idOrdreMission}`}>
                    Ordre de mission
                </Link>
            )}
            {!visaFkt && (
                <Link className="btn" to={`/descentes/${descente.idDescente}/viser-fkt`}>
                    Viser FKT
                </Link>
            )}
        </>
    );

    return (
        <>
            <Fiche
                titre={`Descente ${descente.idDescente} (Date : ${formaterDate(descente.dateDescente)})`}
                donnees={descente}
                sections={sectionsDescente(visas)}
                actions={actions}
            />
            <PiecesJointes
                typeObjet="DESCENTE"
                idObjet={descente.idDescente}
                categorie="Photo de descente"
            />
        </>
    );
};

const DescenteFiche = () => {
    const { idDescente } = useParams();
    if (!idDescente) return <p role="alert">Descente introuvable.</p>;
    return <ChargementFiche key={idDescente} idDescente={idDescente} />;
};

export default DescenteFiche;