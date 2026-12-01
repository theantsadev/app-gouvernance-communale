import { useEffect, useState } from "react";
import { useChargement } from "../../../hooks/useChargement";
import { rechercherPersonnes } from "../../../services/signalementApi";
import type { DemandeurRequest, PersonneResponse } from "../../../types/signalement";

type DemandeursSelectionProps = {
    demandeurs: DemandeurRequest[];
    modifierDemandeurs: (demandeurs: DemandeurRequest[]) => void;
};

const DemandeursSelection = ({
    demandeurs,
    modifierDemandeurs,
}: DemandeursSelectionProps) => {
    const [recherche, setRecherche] = useState("");
    const [rechercheDifferee, setRechercheDifferee] = useState("");
    const [ajoutOuvert, setAjoutOuvert] = useState(false);
    const [nouveauNom, setNouveauNom] = useState("");
    const [nouveauPrenom, setNouveauPrenom] = useState("");
    const [nouveauTelephone, setNouveauTelephone] = useState("");
    const [erreurAjout, setErreurAjout] = useState<string | null>(null);

    useEffect(() => {
        const terme = recherche.trim();
        const temporisateur = window.setTimeout(
            () => setRechercheDifferee(terme.length >= 2 ? terme : ""),
            300,
        );
        return () => window.clearTimeout(temporisateur);
    }, [recherche]);

    const { donnees: resultats, chargement, erreur } =
        useChargement<PersonneResponse[]>(
            () => rechercheDifferee
                ? rechercherPersonnes(rechercheDifferee)
                : Promise.resolve([]),
            [],
            [rechercheDifferee],
        );

    const ajouterPersonneExistante = (personne: PersonneResponse) => {
        if (demandeurs.some((demandeur) => demandeur.idPersonne === personne.idPersonne)) {
            setErreurAjout("Ce demandeur est déjà ajouté.");
            return;
        }

        modifierDemandeurs([
            ...demandeurs,
            {
                idPersonne: personne.idPersonne,
                nom: personne.nom,
                prenom: personne.prenom,
                telephone: personne.telephone,
            },
        ]);
        setRecherche("");
        setErreurAjout(null);
    };

    const ajouterNouveauDemandeur = () => {
        const nom = nouveauNom.trim();
        if (!nom) {
            setErreurAjout("Le nom du demandeur est obligatoire.");
            return;
        }
        if (demandeurs.some((demandeur) =>
            (demandeur.nom ?? "").toLocaleLowerCase() === nom.toLocaleLowerCase()
            && (demandeur.telephone ?? "") === nouveauTelephone.trim())) {
            setErreurAjout("Ce demandeur est déjà ajouté.");
            return;
        }

        modifierDemandeurs([
            ...demandeurs,
            {
                idPersonne: null,
                nom,
                prenom: nouveauPrenom.trim() || null,
                telephone: nouveauTelephone.trim() || null,
            },
        ]);
        setNouveauNom("");
        setNouveauPrenom("");
        setNouveauTelephone("");
        setAjoutOuvert(false);
        setErreurAjout(null);
    };

    const retirerDemandeur = (indexARetirer: number) => {
        modifierDemandeurs(demandeurs.filter((_, index) => index !== indexARetirer));
        setErreurAjout(null);
    };

    return (
        <fieldset className="signalement-demandeurs">
            <legend>Demandeurs</legend>
            <p className="signalement-aide">Facultatif : sélectionnez une personne existante ou ajoutez-en une.</p>

            <label className="form-champ">
                <span>Rechercher par nom ou téléphone</span>
                <input
                    type="search"
                    value={recherche}
                    onChange={(event) => setRecherche(event.target.value)}
                    autoComplete="off"
                />
            </label>

            {recherche.trim().length > 0 && recherche.trim().length < 2 && (
                <p>Saisissez au moins deux caractères.</p>
            )}
            {rechercheDifferee === recherche.trim() && erreur && (
                <p className="form-erreur" role="alert">{erreur.message}</p>
            )}
            {recherche.trim().length >= 2 && (rechercheDifferee !== recherche.trim() || chargement) && (
                <p>Recherche en cours...</p>
            )}
            {rechercheDifferee === recherche.trim() && !chargement && !erreur && resultats.length === 0 && (
                <p>Aucun demandeur trouvé.</p>
            )}

            {rechercheDifferee === recherche.trim() && !chargement && !erreur && resultats.length > 0 && (
                <ul className="signalement-resultats-personnes">
                    {resultats.map((personne) => (
                        <li key={personne.idPersonne}>
                            <span>
                                {personne.nom} {personne.prenom ?? ""}
                                {personne.telephone ? ` — ${personne.telephone}` : ""}
                            </span>
                            <button type="button" onClick={() => ajouterPersonneExistante(personne)}>
                                Ajouter
                            </button>
                        </li>
                    ))}
                </ul>
            )}

            <button type="button" onClick={() => setAjoutOuvert((ouvert) => !ouvert)}>
                {ajoutOuvert ? "Annuler l’ajout" : "Ajouter un nouveau demandeur"}
            </button>

            {ajoutOuvert && (
                <div className="signalement-nouveau-demandeur">
                    <label className="form-champ">
                        <span>Nom <span className="form-obligatoire">*</span></span>
                        <input
                            value={nouveauNom}
                            onChange={(event) => setNouveauNom(event.target.value)}
                            maxLength={100}
                            required
                        />
                    </label>
                    <label className="form-champ">
                        <span>Prénom</span>
                        <input
                            value={nouveauPrenom}
                            onChange={(event) => setNouveauPrenom(event.target.value)}
                            maxLength={100}
                        />
                    </label>
                    <label className="form-champ">
                        <span>Téléphone</span>
                        <input
                            type="tel"
                            value={nouveauTelephone}
                            onChange={(event) => setNouveauTelephone(event.target.value)}
                            maxLength={30}
                        />
                    </label>
                    <button type="button" onClick={ajouterNouveauDemandeur}>
                        Ajouter à la saisie
                    </button>
                </div>
            )}

            {erreurAjout && <p className="form-erreur-champ" role="alert">{erreurAjout}</p>}

            {demandeurs.length > 0 && (
                <ul className="signalement-demandeurs-ajoutes">
                    {demandeurs.map((demandeur, index) => (
                        <li key={demandeur.idPersonne ?? `${demandeur.nom}-${index}`}>
                            <span>
                                {demandeur.nom} {demandeur.prenom ?? ""}
                                {demandeur.telephone ? ` — ${demandeur.telephone}` : ""}
                            </span>
                            <button
                                type="button"
                                aria-label={`Retirer ${demandeur.nom} des demandeurs`}
                                onClick={() => retirerDemandeur(index)}
                            >
                                Retirer
                            </button>
                        </li>
                    ))}
                </ul>
            )}
        </fieldset>
    );
};

export default DemandeursSelection;
