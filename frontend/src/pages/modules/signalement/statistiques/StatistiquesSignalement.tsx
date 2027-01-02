import { useState, type FormEvent } from "react";
import "../../../../assets/css/form-style.css";
import "../../../../assets/css/statistiques-style.css";
import CarteIndicateur from "../../../../components/statistiques/CarteIndicateur";
import GraphiqueBarres from "../../../../components/statistiques/GraphiqueBarres";
import GraphiqueCirculaire from "../../../../components/statistiques/GraphiqueCirculaire";
import GraphiqueLigne from "../../../../components/statistiques/GraphiqueLigne";
import { useChargement } from "../../../../hooks/useChargement";
import { consulterStatistiquesSignalements } from "../../../../services/statistiqueApi";
import { listerFkt, listerStatuts, listerTypesSignalement } from "../../../../services/referentielApi";
import type { OptionResponse } from "../../../../types/referentiel";
import type { StatistiquesSignalement, StatistiquesSignalementFiltres } from "../../../../types/statistiques";

const STATISTIQUES_VIDES: StatistiquesSignalement = {
    dateReceptionDebut: null,
    dateReceptionFin: null,
    nombreSignalements: 0,
    nombreClotures: 0,
    nombreEnCours: 0,
    nombreEnAttente: 0,
    nombreAnnules: 0,
    delaiMoyenJoursOuvres: null,
    signalementsParFkt: [],
    signalementsParType: [],
    delaisParSemaine: [],
    interventionsParEtat: [],
};

const creerFiltresParDefaut = (): StatistiquesSignalementFiltres => {
    const aujourdHui = new Date();
    return {
        dateReceptionDebut: `${aujourdHui.getFullYear()}-${String(aujourdHui.getMonth() + 1).padStart(2, "0")}-01`,
        dateReceptionFin: [
            aujourdHui.getFullYear(),
            String(aujourdHui.getMonth() + 1).padStart(2, "0"),
            String(aujourdHui.getDate()).padStart(2, "0"),
        ].join("-"),
    };
};

type SelecteurStatistiqueProps = {
    id: string;
    libelle: string;
    options: OptionResponse[];
    valeur: string;
    valeurVide: string;
    changerValeur: (valeur: string) => void;
};

const SelecteurStatistique = ({
    id,
    libelle,
    options,
    valeur,
    valeurVide,
    changerValeur,
}: SelecteurStatistiqueProps) => (
    <label className="form-champ" htmlFor={id}>
        <span>{libelle}</span>
        <select id={id} value={valeur ?? ""} onChange={(event) => changerValeur(event.target.value)}>
            <option value="">{valeurVide}</option>
            {options.map((option) => (
                <option key={option.id} value={option.id}>{option.libelle}</option>
            ))}
        </select>
    </label>
);

const StatistiquesSignalement = () => {
    const [filtres, setFiltres] = useState<StatistiquesSignalementFiltres>(creerFiltresParDefaut);
    const [filtresAppliques, setFiltresAppliques] = useState(filtres);
    const {
        donnees: statistiques,
        chargement,
        erreur,
    } = useChargement<StatistiquesSignalement>(
        () => consulterStatistiquesSignalements(filtresAppliques),
        STATISTIQUES_VIDES,
        [
            filtresAppliques.dateReceptionDebut,
            filtresAppliques.dateReceptionFin,
            filtresAppliques.idFkt,
            filtresAppliques.idTypeSignalement,
            filtresAppliques.idStatut,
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

    const modifierFiltre = (cle: keyof StatistiquesSignalementFiltres, valeur: string) => {
        setFiltres((anciens) => ({ ...anciens, [cle]: valeur || undefined }));
    };

    const appliquerFiltres = (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        setFiltresAppliques({ ...filtres });
    };

    const reinitialiserFiltres = () => {
        const filtresParDefaut = creerFiltresParDefaut();
        setFiltres(filtresParDefaut);
        setFiltresAppliques(filtresParDefaut);
    };

    const erreurReferentiels = erreurFkts ?? erreurTypes ?? erreurStatuts;
    const formatMoyenne = statistiques.delaiMoyenJoursOuvres === null
        ? "—"
        : new Intl.NumberFormat("fr-FR", { maximumFractionDigits: 1 })
            .format(statistiques.delaiMoyenJoursOuvres);

    return (
        <section className="statistiques-page">
            <header className="statistiques-entete">
                <div>
                    <h1>Statistiques des signalements</h1>
                    <p>Suivez les volumes, leur répartition et l’avancement des interventions.</p>
                </div>
            </header>

            <form className="statistiques-filtres" onSubmit={appliquerFiltres}>
                <fieldset className="statistiques-periode">
                    <legend>Période de réception</legend>
                    <label className="form-champ" htmlFor="statistiques-date-debut">
                        <span>Du</span>
                        <input
                            id="statistiques-date-debut"
                            type="date"
                            value={filtres.dateReceptionDebut ?? ""}
                            max={filtres.dateReceptionFin}
                            onChange={(event) => modifierFiltre("dateReceptionDebut", event.target.value)}
                        />
                    </label>
                    <label className="form-champ" htmlFor="statistiques-date-fin">
                        <span>Au</span>
                        <input
                            id="statistiques-date-fin"
                            type="date"
                            value={filtres.dateReceptionFin ?? ""}
                            min={filtres.dateReceptionDebut}
                            onChange={(event) => modifierFiltre("dateReceptionFin", event.target.value)}
                        />
                    </label>
                </fieldset>
                <SelecteurStatistique
                    id="statistiques-fkt"
                    libelle="Fokontany"
                    options={fkts}
                    valeur={filtres.idFkt ?? ""}
                    valeurVide="Tous les FKT"
                    changerValeur={(valeur) => modifierFiltre("idFkt", valeur)}
                />
                <SelecteurStatistique
                    id="statistiques-type"
                    libelle="Type de signalement"
                    options={types}
                    valeur={filtres.idTypeSignalement ?? ""}
                    valeurVide="Tous les types"
                    changerValeur={(valeur) => modifierFiltre("idTypeSignalement", valeur)}
                />
                <SelecteurStatistique
                    id="statistiques-statut"
                    libelle="Statut"
                    options={statuts}
                    valeur={filtres.idStatut ?? ""}
                    valeurVide="Tous les statuts"
                    changerValeur={(valeur) => modifierFiltre("idStatut", valeur)}
                />
                <div className="statistiques-actions">
                    <button className="statistiques-reset" type="button" onClick={reinitialiserFiltres}>
                        Réinitialiser
                    </button>
                    <button className="form-bouton" type="submit">Appliquer les filtres</button>
                </div>
            </form>

            {erreur && <p className="statistiques-erreur" role="alert">{erreur.message}</p>}
            {erreurReferentiels && (
                <p className="statistiques-erreur" role="alert">
                    Impossible de charger tous les filtres : {erreurReferentiels.message}
                </p>
            )}
            {chargement && <p className="statistiques-chargement" role="status">Chargement des statistiques…</p>}

            {!erreur && !chargement && (
                <>
                    <div className="statistiques-indicateurs">
                        <CarteIndicateur libelle="Signalements reçus" valeur={statistiques.nombreSignalements} />
                        <CarteIndicateur libelle="Clôturés" valeur={statistiques.nombreClotures} />
                        <CarteIndicateur libelle="En cours" valeur={statistiques.nombreEnCours} />
                        <CarteIndicateur libelle="En attente" valeur={statistiques.nombreEnAttente} />
                        <CarteIndicateur libelle="Annulés" valeur={statistiques.nombreAnnules} />
                        <CarteIndicateur
                            libelle="Délai moyen de résolution"
                            valeur={formatMoyenne}
                            detail="Jours ouvrés, hors jours fériés"
                        />
                    </div>

                    <div className="statistiques-graphiques">
                        <GraphiqueBarres
                            titre="Signalements par FKT"
                            donnees={statistiques.signalementsParFkt}
                        />
                        <GraphiqueCirculaire
                            titre="Signalements par type"
                            donnees={statistiques.signalementsParType}
                        />
                        <GraphiqueLigne
                            titre="Délai moyen par semaine de réception"
                            donnees={statistiques.delaisParSemaine}
                        />
                        <GraphiqueCirculaire
                            titre="Interventions par état"
                            donnees={statistiques.interventionsParEtat}
                        />
                    </div>
                </>
            )}
        </section>
    );
};

export default StatistiquesSignalement;
