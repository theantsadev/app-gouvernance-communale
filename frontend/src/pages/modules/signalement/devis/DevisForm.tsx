import { useState } from "react";
import { useNavigate, useParams } from "react-router";
import { useFormContext } from "../../../../components/ui/form/FormContext";
import FormEntite from "../../../../components/ui/form/FormEntite";
import Table from "../../../../components/ui/table/Table";
import { creerDevis } from "../../../../services/devisApi";
import type { Colonne } from "../../../../types/colonne";
import { maintenantPourInput } from "../../../../utils/date";
import { defEntite } from "../../../../utils/entiteMeta";
import { erreurChamp, messageDuChamp } from "../../../../utils/formulaire";
import { arrondir, formaterMontant, versNombre } from "../../../../utils/montant";

// Affichage : unités proposées pour les lignes du devis.
const UNITES_DEVIS = ["Kg", "m", "m²", "m³", "Sac", "Unité", "Forfait"];

type DevisValeurs = {
    dateEtablissement: string;
};

// Affichage : les champs numériques restent des chaînes pendant la saisie.
type LigneSaisie = {
    idLocal: number;
    designation: string;
    unite: string;
    prixUnitaire: string;
    quantite: string;
};

// Affichage : ligne de saisie complétée par son montant calculé.
type LigneVue = LigneSaisie & { montant: number };

// Affichage : identifiant local stable pour le suivi des lignes par React.
let compteurLignes = 0;
const ligneVide = (): LigneSaisie => ({
    idLocal: ++compteurLignes,
    designation: "",
    unite: "",
    prixUnitaire: "",
    quantite: "",
});

// Intégration : ignore une ligne laissée vide lors de l'envoi.
const estVide = (ligne: LigneSaisie) =>
    ligne.designation.trim() === "" && ligne.prixUnitaire === "" && ligne.quantite === "";

// Affichage : contrôle avant envoi ; le back refait ces contrôles et fait foi
const validerLignes = (lignes: LigneSaisie[]): string | null => {
    if (lignes.every(estVide)) return "Ajoutez au moins une ligne au devis.";
    for (const [index, ligne] of lignes.entries()) {
        if (estVide(ligne)) continue;
        const numero = index + 1;
        if (!ligne.designation.trim()) return `Ligne ${numero} : la désignation est obligatoire.`;
        if (!ligne.unite) return `Ligne ${numero} : l'unité est obligatoire.`;
        if (ligne.quantite === "" || versNombre(ligne.quantite) <= 0)
            return `Ligne ${numero} : la quantité doit être supérieure à 0.`;
        if (ligne.prixUnitaire === "" || versNombre(ligne.prixUnitaire) < 0)
            return `Ligne ${numero} : le prix unitaire est obligatoire et ne peut pas être négatif.`;
    }
    return null;
};

const metaDevis = defEntite<DevisValeurs>({
    dateEtablissement: { label: "Date d'établissement", type: "datetime-local", required: true },
});

type DevisLignesProps = {
    lignes: LigneSaisie[];
    onModifier: (idLocal: number, modification: Partial<LigneSaisie>) => void;
    onRetirer: (idLocal: number) => void;
    onAjouter: () => void;
    onToutEffacer: () => void;
};

// Affichage : tableau de saisie des lignes du devis, avec montants et total calculés
const DevisLignes = ({ lignes, onModifier, onRetirer, onAjouter, onToutEffacer }: DevisLignesProps) => {
    const { erreur } = useFormContext();
    const message = messageDuChamp(erreur, "lignes");

    const lignesVue: LigneVue[] = lignes.map((ligne) => ({
        ...ligne,
        montant: arrondir(versNombre(ligne.quantite) * versNombre(ligne.prixUnitaire)),
    }));
    const montantTotal = arrondir(lignesVue.reduce((somme, ligne) => somme + ligne.montant, 0));

    const colonnes: Colonne<LigneVue>[] = [
        {
            cle: "designation", titre: "Désignation",
            afficher: (ligne) => (
                <input
                    type="text" id={`designation-${ligne.idLocal}`} aria-label="Désignation" autoComplete="off"
                    value={ligne.designation}
                    onChange={(event) => onModifier(ligne.idLocal, { designation: event.target.value })}
                />
            ),
        },
        {
            cle: "unite", titre: "Unité",
            afficher: (ligne) => (
                <select
                    id={`unite-${ligne.idLocal}`} aria-label="Unité"
                    value={ligne.unite}
                    onChange={(event) => onModifier(ligne.idLocal, { unite: event.target.value })}
                >
                    <option value="">—</option>
                    {UNITES_DEVIS.map((unite) => <option key={unite} value={unite}>{unite}</option>)}
                </select>
            ),
        },
        {
            cle: "prixUnitaire", titre: "Prix unitaire",
            afficher: (ligne) => (
                <input
                    type="number" min="0" step="any" id={`prix-${ligne.idLocal}`} aria-label="Prix unitaire"
                    value={ligne.prixUnitaire}
                    onChange={(event) => onModifier(ligne.idLocal, { prixUnitaire: event.target.value })}
                />
            ),
        },
        {
            cle: "quantite", titre: "Quantité",
            afficher: (ligne) => (
                <input
                    type="number" min="0" step="any" id={`quantite-${ligne.idLocal}`} aria-label="Quantité"
                    value={ligne.quantite}
                    onChange={(event) => onModifier(ligne.idLocal, { quantite: event.target.value })}
                />
            ),
        },
        { cle: "montant", titre: "Montant", afficher: (ligne) => formaterMontant(ligne.montant) },
        {
            cle: "actions", titre: "Actions",
            afficher: (ligne) => (
                <button type="button" aria-label="Retirer la ligne" onClick={() => onRetirer(ligne.idLocal)}>✕</button>
            ),
        },
    ];

    return (
        <fieldset>
            <legend>Lignes du devis</legend>

            <label>
                Montant total{" "}
                <input id="montant-total" readOnly value={formaterMontant(montantTotal)} />
            </label>

            {/* Affichage : une entrée dans un champ de ligne ne doit pas établir le devis. */}
            <div onKeyDown={(event) => {
                if (event.key === "Enter" && event.target instanceof HTMLInputElement) event.preventDefault();
            }}>
                <Table
                    colonnes={colonnes}
                    lignes={lignesVue}
                    obtenirCle={(ligne) => String(ligne.idLocal)}
                    messageVide="Aucune ligne."
                />
            </div>

            {message && <p className="form-erreur-champ" role="alert">{message}</p>}

            <button type="button" onClick={onAjouter}>Ajouter une nouvelle ligne vide</button>
            <button type="button" onClick={onToutEffacer}>Tout effacer</button>
        </fieldset>
    );
};

const DevisFormulaire = ({ idSignalement }: { idSignalement: string }) => {
    const navigate = useNavigate();
    const [lignes, setLignes] = useState<LigneSaisie[]>(() => [ligneVide()]);
    const cheminFiche = `/signalements/${idSignalement}`;

    const modifierLigne = (idLocal: number, modification: Partial<LigneSaisie>) =>
        setLignes((courantes) => courantes.map((ligne) =>
            ligne.idLocal === idLocal ? { ...ligne, ...modification } : ligne));

    // Affichage : conserve une ligne de saisie, même après le dernier retrait.
    const retirerLigne = (idLocal: number) =>
        setLignes((courantes) => {
            const restantes = courantes.filter((ligne) => ligne.idLocal !== idLocal);
            return restantes.length > 0 ? restantes : [ligneVide()];
        });

    const toutEffacer = () => {
        if (!lignes.every(estVide) && !window.confirm("Effacer toutes les lignes du devis ?")) return;
        setLignes([ligneVide()]);
    };

    // Intégration : contrôle les lignes, appelle l'API puis revient à la fiche
    const envoyer = async (saisie: DevisValeurs) => {
        const message = validerLignes(lignes);
        if (message) throw erreurChamp("lignes", message);

        const devis = await creerDevis({
            idSignalement,
            dateEtablissement: saisie.dateEtablissement,
            lignes: lignes.filter((ligne) => !estVide(ligne)).map((ligne) => ({
                designation: ligne.designation.trim(),
                unite: ligne.unite,
                quantite: versNombre(ligne.quantite),
                prixUnitaire: versNombre(ligne.prixUnitaire),
            })),
        });
        // Intégration : va vers la fiche du devis créé
        navigate(`/devis/${devis.idDevis}`);
    };

    return (
        <section aria-labelledby="devis-titre">
            <h1 id="devis-titre">Établir le devis du signalement {idSignalement}</h1>
            <FormEntite
                meta={metaDevis}
                envoyer={envoyer}
                valeursDepart={{ dateEtablissement: maintenantPourInput() }}
                libelleBouton="Établir le devis"
                libelleBoutonEnCours="Établissement en cours..."
            >
                <DevisLignes
                    lignes={lignes}
                    onModifier={modifierLigne}
                    onRetirer={retirerLigne}
                    onAjouter={() => setLignes((courantes) => [...courantes, ligneVide()])}
                    onToutEffacer={toutEffacer}
                />
                <button type="button" onClick={() => navigate(cheminFiche)}>Annuler</button>
            </FormEntite>
        </section>
    );
};

const DevisForm = () => {
    const { idSignalement } = useParams();
    if (!idSignalement) return <p role="alert">Signalement introuvable.</p>;
    return <DevisFormulaire key={idSignalement} idSignalement={idSignalement} />;
};

export default DevisForm;