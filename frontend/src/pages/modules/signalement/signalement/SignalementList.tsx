import { useState, type FormEvent } from "react";
import { Link } from "react-router";
import "../../../../assets/css/signalement-list-style.css";
import Table from "../../../../components/ui/table/Table";
import { useChargement } from "../../../../hooks/useChargement";
import {
    listerCanaux,
    listerFkt,
    listerStatuts,
    listerTypesSignalement,
    listerUrgences,
} from "../../../../services/referentielApi";
import { rechercherSignalements } from "../../../../services/signalementApi";
import type { Colonne } from "../../../../types/colonne";
import type { OptionResponse } from "../../../../types/referentiel";
import type { SignalementFiltres, SignalementResponse } from "../../../../types/signalement";
import { formaterDate } from "../../../../utils/date";

const TAILLE_PAGE = 8;

const colonnes: Colonne<SignalementResponse>[] = [
    {
        cle: "idSignalement",
        titre: "Réf.",
        afficher: (signalement) => (
            <Link to={`/signalements/${signalement.idSignalement}`}>{signalement.idSignalement}</Link>
        ),
    },
    { cle: "dateReception", titre: "Date réception", afficher: (s) => formaterDate(s.dateReception) },
    { cle: "objet", titre: "Objet", afficher: (s) => s.objet ?? "—" },
    { cle: "libelleFkt", titre: "FKT", afficher: (s) => s.libelleFkt ?? "—" },
    {
        cle: "quartier",
        titre: "Localisation",
        afficher: (s) => [s.quartier, s.lot].filter(Boolean).join(", ") || "—",
    },
    { cle: "libelleUrgence", titre: "Urgence", afficher: (s) => s.libelleUrgence ?? "—" },
    { cle: "libelleStatut", titre: "Statut" },
    { cle: "libelleCanal", titre: "Canal" },
    {
        cle: "actions",
        titre: "Actions",
        afficher: (s) => (
            <Link
                className="signalement-liste-action"
                to={`/signalements/${s.idSignalement}`}
                aria-label={`Consulter le signalement ${s.idSignalement}`}
                title="Consulter"
            >
                Voir
            </Link>
        ),
    },
];

type SelecteurFiltreProps = {
    id: string;
    libelle: string;
    options: OptionResponse[];
    valeur: string;
    changerValeur: (valeur: string) => void;
    valeurVide: string;
};

const SelecteurFiltre = ({
    id,
    libelle,
    options,
    valeur,
    changerValeur,
    valeurVide,
}: SelecteurFiltreProps) => (
    <label className="form-champ" htmlFor={id}>
        <span>{libelle}</span>
        <select id={id} value={valeur} onChange={(event) => changerValeur(event.target.value)}>
            <option value="">{valeurVide}</option>
            {options.map((option) => (
                <option key={option.id} value={option.id}>{option.libelle}</option>
            ))}
        </select>
    </label>
);

const SignalementList = () => {
    const [recherche, setRecherche] = useState("");
    const [idFkt, setIdFkt] = useState("");
    const [idTypeSignalement, setIdTypeSignalement] = useState("");
    const [idStatut, setIdStatut] = useState("");
    const [idUrgence, setIdUrgence] = useState("");
    const [idCanal, setIdCanal] = useState("");
    const [dateReceptionDebut, setDateReceptionDebut] = useState("");
    const [dateReceptionFin, setDateReceptionFin] = useState("");
    const [filtresAppliques, setFiltresAppliques] = useState<SignalementFiltres>({});
    const [pageActuelle, setPageActuelle] = useState(0);

    const { donnees: signalements, chargement, erreur } = useChargement<SignalementResponse[]>(
        () => rechercherSignalements(filtresAppliques),
        [],
        [
            filtresAppliques.recherche,
            filtresAppliques.idFkt,
            filtresAppliques.idTypeSignalement,
            filtresAppliques.idStatut,
            filtresAppliques.idUrgence,
            filtresAppliques.idCanal,
            filtresAppliques.dateReceptionDebut,
            filtresAppliques.dateReceptionFin,
        ],
    );
    const { donnees: fkts, erreur: erreurFkts } = useChargement<OptionResponse[]>(listerFkt, []);
    const { donnees: types, erreur: erreurTypes } = useChargement<OptionResponse[]>(
        () => listerTypesSignalement(),
        [],
    );
    const { donnees: statuts, erreur: erreurStatuts } = useChargement<OptionResponse[]>(
        () => listerStatuts("SIGNALEMENT"),
        [],
    );
    const { donnees: urgences, erreur: erreurUrgences } = useChargement<OptionResponse[]>(listerUrgences, []);
    const { donnees: canaux, erreur: erreurCanaux } = useChargement<OptionResponse[]>(listerCanaux, []);

    const appliquerFiltres = (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const terme = recherche.trim();
        setFiltresAppliques({
            recherche: terme.length >= 2 ? terme : undefined,
            idFkt: idFkt || undefined,
            idTypeSignalement: idTypeSignalement || undefined,
            idStatut: idStatut || undefined,
            idUrgence: idUrgence || undefined,
            idCanal: idCanal || undefined,
            dateReceptionDebut: dateReceptionDebut || undefined,
            dateReceptionFin: dateReceptionFin || undefined,
        });
        setPageActuelle(0);
    };

    const reinitialiserFiltres = () => {
        setRecherche("");
        setIdFkt("");
        setIdTypeSignalement("");
        setIdStatut("");
        setIdUrgence("");
        setIdCanal("");
        setDateReceptionDebut("");
        setDateReceptionFin("");
        setFiltresAppliques({});
        setPageActuelle(0);
    };

    const erreurChargement = erreur ?? erreurFkts ?? erreurTypes ?? erreurStatuts ?? erreurUrgences ?? erreurCanaux;
    const nombrePages = Math.ceil(signalements.length / TAILLE_PAGE);
    const debutPage = Math.max(0, Math.min(pageActuelle - 2, nombrePages - 5));
    const pagesVisibles = Array.from(
        { length: Math.min(5, nombrePages) },
        (_, index) => debutPage + index,
    );
    const signalementsAffiches = signalements.slice(
        pageActuelle * TAILLE_PAGE,
        (pageActuelle + 1) * TAILLE_PAGE,
    );
    const premierResultat = signalements.length === 0 ? 0 : pageActuelle * TAILLE_PAGE + 1;
    const dernierResultat = Math.min((pageActuelle + 1) * TAILLE_PAGE, signalements.length);

    return (
        <section className="signalement-liste">
            <header className="signalement-liste-entete">
                <div>
                    <h1>Liste des signalements</h1>
                    <p>Consultez les signalements reçus par la commune.</p>
                </div>
                <Link className="btn" to="/signalements/creer">Créer un signalement</Link>
            </header>

            <form className="signalement-liste-filtres" onSubmit={appliquerFiltres}>
                <label className="form-champ" htmlFor="signalement-recherche">
                    <span>Recherche rapide</span>
                    <input
                        id="signalement-recherche"
                        type="search"
                        placeholder="Référence, objet ou mots-clés..."
                        value={recherche}
                        onChange={(event) => setRecherche(event.target.value)}
                        autoComplete="off"
                    />
                </label>

                <SelecteurFiltre
                    id="signalement-fkt"
                    libelle="Fokontany"
                    options={fkts}
                    valeur={idFkt}
                    changerValeur={setIdFkt}
                    valeurVide="Tous les FKT"
                />
                <SelecteurFiltre
                    id="signalement-type"
                    libelle="Type"
                    options={types}
                    valeur={idTypeSignalement}
                    changerValeur={setIdTypeSignalement}
                    valeurVide="Tous les types"
                />
                <SelecteurFiltre
                    id="signalement-statut"
                    libelle="Statut"
                    options={statuts}
                    valeur={idStatut}
                    changerValeur={setIdStatut}
                    valeurVide="Tous les statuts"
                />
                <SelecteurFiltre
                    id="signalement-urgence"
                    libelle="Urgence"
                    options={urgences}
                    valeur={idUrgence}
                    changerValeur={setIdUrgence}
                    valeurVide="Toutes les urgences"
                />

                <fieldset className="signalement-liste-periode">
                    <legend>Période de réception</legend>
                    <label className="form-champ" htmlFor="signalement-date-debut">
                        <span>Du</span>
                        <input
                            id="signalement-date-debut"
                            type="date"
                            value={dateReceptionDebut}
                            onChange={(event) => setDateReceptionDebut(event.target.value)}
                        />
                    </label>
                    <label className="form-champ" htmlFor="signalement-date-fin">
                        <span>Au</span>
                        <input
                            id="signalement-date-fin"
                            type="date"
                            value={dateReceptionFin}
                            onChange={(event) => setDateReceptionFin(event.target.value)}
                        />
                    </label>
                </fieldset>
                <SelecteurFiltre
                    id="signalement-canal"
                    libelle="Canal"
                    options={canaux}
                    valeur={idCanal}
                    changerValeur={setIdCanal}
                    valeurVide="Tous les canaux"
                />

                <div className="signalement-liste-actions-filtres">
                    <button className="signalement-liste-reset" type="button" onClick={reinitialiserFiltres}>
                        Réinitialiser
                    </button>
                    <button className="form-bouton" type="submit">Appliquer les filtres</button>
                </div>
            </form>

            {recherche.trim().length === 1 && (
                <p className="signalement-liste-aide">Saisissez au moins deux caractères pour la recherche rapide.</p>
            )}
            {erreurChargement && <p className="form-erreur" role="alert">{erreurChargement.message}</p>}

            <section className="signalement-liste-resultats" aria-label="Résultats des signalements">
                <p className="signalement-liste-compteur">
                    {chargement ? "Recherche des signalements..." : `${signalements.length} signalement(s) trouvé(s)`}
                </p>
                <Table
                    colonnes={colonnes}
                    lignes={signalementsAffiches}
                    obtenirCle={(signalement) => signalement.idSignalement}
                    messageVide={chargement ? "Chargement..." : "Aucun signalement."}
                />
                <footer className="signalement-liste-pagination">
                    <span>
                        Affichage de {premierResultat} à {dernierResultat} sur {signalements.length} signalement(s)
                    </span>
                    {nombrePages > 1 && (
                        <nav aria-label="Pagination des signalements">
                            <button
                                type="button"
                                onClick={() => setPageActuelle((page) => page - 1)}
                                disabled={pageActuelle === 0}
                                aria-label="Page précédente"
                            >
                                ‹
                            </button>
                            {pagesVisibles.map((page) => (
                                <button
                                    key={page}
                                    type="button"
                                    onClick={() => setPageActuelle(page)}
                                    aria-current={pageActuelle === page ? "page" : undefined}
                                >
                                    {page + 1}
                                </button>
                            ))}
                            <button
                                type="button"
                                onClick={() => setPageActuelle((page) => page + 1)}
                                disabled={pageActuelle >= nombrePages - 1}
                                aria-label="Page suivante"
                            >
                                ›
                            </button>
                        </nav>
                    )}
                </footer>
            </section>
        </section>
    );
};

export default SignalementList;
