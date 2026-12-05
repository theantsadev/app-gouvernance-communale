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

export type DevisLigneResponse = {
    idDevisLigne: string;
    designation: string;
    unite: string;
    quantite: number;
    prixUnitaire: number;
    montant: number;
};

export type DevisResponse = {
    idDevis: string;
    idSignalement: string;
    version: number;
    montantTotal: number;
    dateEtablissement: string;
    idStatut: string;
    libelleStatut: string;
    modifiable: boolean;
    idUtilisateur: string;
    lignes: DevisLigneResponse[];
};