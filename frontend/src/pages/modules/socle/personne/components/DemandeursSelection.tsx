import { useChargement } from "../../../../../hooks/useChargement";
import { rechercherPersonnes } from "../../../../../services/signalementApi";
import type { DemandeurRequest, PersonneResponse } from "../../../../../types/signalement";
import type { EntiteMeta } from "../../../../../types/entiteMeta";
import FormEntite from "../../../../../components/ui/form/FormEntite";
import Table from "../../../../../components/ui/table/Table";
import type { Colonne } from "../../../../../types/colonne";
import { useCallback, useEffect, useState } from "react";
import Popup from "../../../../../components/ui/popup/Popup";
import FormSection from "../../../../../components/ui/form/FormSection";

type DemandeursSelectionProps = {
    demandeurs: DemandeurRequest[];
    modifierDemandeurs: (demandeurs: DemandeurRequest[]) => void;
};

const demandeurMeta: EntiteMeta<DemandeurRequest> = {
    idPersonne: {
        label: "",
        required: false,
        type: "hidden",
    },
    nom: {
        label: "Nom",
        required: true,
    },
    prenom: {
        label: "Prénom",
        required: true,
    },
    telephone: {
        label: "Téléphone",
        required: false,
    },
};

const colonnes: Colonne<any>[] = [
    {
        cle: "nom",
        titre: "Nom",
    },
    {
        cle: "prenom",
        titre: "Prénom"
    },
    {
        cle: "telephone",
        titre: "Téléphone"
    }

];

const DemandeursSelection = ({
    demandeurs,
    modifierDemandeurs,
}: DemandeursSelectionProps) => {


    const colonneActionRetirer: Colonne<DemandeurRequest> = {
        cle: "actions",
        titre: "Actions",
        afficher: (_, index) => (
            <button
                type="button"
                onClick={() => index !== null && retirerDemandeur(index)}
                className="btn btn-danger"
            >
                Retirer
            </button>
        ),
    };

    const colonneActionAjouter: Colonne<PersonneResponse> = {
        cle: "actions",
        titre: "Actions",
        afficher: (personne: PersonneResponse) => (
            <button
                type="button"
                onClick={() => ajouterPersonneExistante(personne)}
                className="btn btn-danger"
            >
                Ajouter
            </button>
        ),
    };


    const [recherche, setRecherche] = useState("");
    const [rechercheDifferee, setRechercheDifferee] = useState("");
    const [ajoutOuvert, setAjoutOuvert] = useState(false);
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

    const ajouterNouveauDemandeur = async (saisie: DemandeurRequest) => {
        const nom = saisie.nom.trim();
        if (!nom) {
            setErreurAjout("Le nom du demandeur est obligatoire.");
            return;
        }
        if (demandeurs.some((demandeur) =>
            (demandeur.nom ?? "").toLocaleLowerCase() === nom.toLocaleLowerCase()
            && (demandeur.telephone ?? "") === (saisie.telephone ?? "").trim())) {
            setErreurAjout("Ce demandeur est déjà ajouté.");
            return;
        }

        modifierDemandeurs([
            ...demandeurs,
            {
                nom,
                prenom: saisie.prenom.trim(),
                telephone: (saisie.telephone ?? "").trim(),
            },
        ]);
        setAjoutOuvert(false);
        setErreurAjout(null);
    };

    const retirerDemandeur = (indexARetirer: number) => {
        modifierDemandeurs(demandeurs.filter((_, index) => index !== indexARetirer));
        setErreurAjout(null);
    };
    const ouvrirAjout = () => {
        setErreurAjout(null);
        setAjoutOuvert(true);
    };
    const fermerAjout = useCallback(() => setAjoutOuvert(false), []);

    return (
        <FormSection titre="Demandeurs">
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
                <Table colonnes={[...colonnes, colonneActionAjouter]} lignes={resultats} obtenirCle={(demandeur, index) => demandeur.idPersonne ?? `${demandeur.nom}-${index}`} />
            )}

            <button type="button" onClick={ouvrirAjout}>Ajouter un nouveau demandeur</button>

            {ajoutOuvert && (
                <Popup titre="Ajouter un demandeur" onFermer={fermerAjout}>
                    {erreurAjout && <p className="form-erreur-champ" role="alert">{erreurAjout}</p>}
                    <FormEntite
                        meta={demandeurMeta}
                        envoyer={ajouterNouveauDemandeur}
                        libelleBouton="Ajouter à la saisie"
                        libelleBoutonEnCours="Ajout en cours..."
                    />
                </Popup>
            )}

            {!ajoutOuvert && erreurAjout && <p className="form-erreur-champ" role="alert">{erreurAjout}</p>}
            {demandeurs.length > 0 && (
                <Table colonnes={[...colonnes, colonneActionRetirer]} lignes={demandeurs} obtenirCle={(demandeur, index) => demandeur.idPersonne ?? `${demandeur.nom}-${index}`} />

            )}
        </FormSection>
    );
};

export default DemandeursSelection;
