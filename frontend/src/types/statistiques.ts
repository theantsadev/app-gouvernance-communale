export type StatistiqueCategorie = {
    id: string;
    libelle: string;
    nombre: number;
};

export type DelaiHebdomadaire = {
    periode: string;
    moyenneJoursOuvres: number;
};

export type StatistiquesSignalement = {
    dateReceptionDebut: string | null;
    dateReceptionFin: string | null;
    nombreSignalements: number;
    nombreClotures: number;
    nombreEnCours: number;
    nombreEnAttente: number;
    nombreAnnules: number;
    delaiMoyenJoursOuvres: number | null;
    signalementsParFkt: StatistiqueCategorie[];
    signalementsParType: StatistiqueCategorie[];
    delaisParSemaine: DelaiHebdomadaire[];
    interventionsParEtat: StatistiqueCategorie[];
};

export type StatistiquesSignalementFiltres = {
    dateReceptionDebut?: string;
    dateReceptionFin?: string;
    idFkt?: string;
    idTypeSignalement?: string;
    idStatut?: string;
};
