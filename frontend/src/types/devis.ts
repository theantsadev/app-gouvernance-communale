export type DevisLigneRequest = {
    designation: string;
    unite: string;
    quantite: number;
    prixUnitaire: number;
};

export type DevisRequest = {
    idSignalement: string;
    dateEtablissement: string;       // Intégration : valeur du champ datetime-local.
    lignes: DevisLigneRequest[];
};

// Intégration : réponse à aligner avec le contrat du back.
export type DevisResponse = {
    idDevis: string;
    idSignalement: string;
    version: number;
    montantTotal: number;
    dateEtablissement: string;
    idStatut: string;
    libelleStatut: string;
};