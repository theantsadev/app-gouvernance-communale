import Table from "../../../../../components/ui/table/Table";
import type { Colonne } from "../../../../../types/colonne";
import type { DevisLigneResponse } from "../../../../../types/devis";
import { formaterMontant } from "../../../../../utils/montant";

const colonnes: Colonne<DevisLigneResponse>[] = [
    { cle: "designation", titre: "Désignation" },
    { cle: "quantite", titre: "Quantité", afficher: (ligne) => formaterMontant(ligne.quantite) },
    { cle: "unite", titre: "Unité" },
    { cle: "prixUnitaire", titre: "Prix unitaire", afficher: (ligne) => formaterMontant(ligne.prixUnitaire) },
    { cle: "montant", titre: "Montant", afficher: (ligne) => formaterMontant(ligne.montant) },
];

// Affichage : lignes d'un devis en lecture seule
const DevisLignesTable = ({ lignes }: { lignes: DevisLigneResponse[] }) => (
    <Table colonnes={colonnes} lignes={lignes} obtenirCle={(ligne) => ligne.idDevisLigne} messageVide="Aucune ligne." />
);

export default DevisLignesTable;