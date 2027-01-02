import type { PointGeographique } from "./point";

export type PersonneResponse = {
    idPersonne: string;
    nom: string;
    prenom: string;
    telephone?: string;
};

export type DemandeurRequest =
    {
        idPersonne?: string;
        nom: string;
        prenom: string;
        telephone?: string;
    };

export type SignalementRequest = {
    objet: string | null;
    description: string;
    quartier: string | null;
    lot: string | null;
    dateLettre: string | null;
    dateReception: string;
    idFkt: string;
    idService: string;
    idCanal: string;
    demandeurs: DemandeurRequest[];
    point: PointGeographique | null;
};

export type SignalementResponse = {
    idSignalement: string;
    objet: string | null;
    description: string;
    quartier: string | null;
    lot: string | null;
    dateLettre: string | null;
    dateReception: string;
    dateCreation: string;
    dateModification: string;
    idStatut: string;
    idFkt: string;
    idService: string;
    idCanal: string;
    idUtilisateur: string;
    demandeurs: PersonneResponse[];
    libelleStatut: string;
    modifiable: boolean;
    libelleFkt: string;
    libelleService: string;
    libelleCanal: string;
    idTypeSignalement: string | null;
    libelleTypeSignalement: string | null;
    idUrgence: string | null;
    libelleUrgence: string | null;
    idRisques: string[];
    libellesRisques: string[];
    point: PointGeographique | null;
};

export type SignalementSuiviResponse = {
    idAction: string;
    dateAction: string;
    action: string;
    libelleAction: string;
    idStatutAvant: string | null;
    libelleStatutAvant: string | null;
    idStatutApres: string | null;
    libelleStatutApres: string | null;
    nomAuteur: string;
    motif: string | null;
};

export type SignalementFiltres = {
    recherche?: string;
    idStatut?: string;
    idFkt?: string;
    idTypeSignalement?: string;
    idUrgence?: string;
    idCanal?: string;
    dateReceptionDebut?: string;
    dateReceptionFin?: string;
};

export type QualificationRequest = {
    idTypeSignalement: string;
    idUrgence: string;
    idRisques: string[];
};
