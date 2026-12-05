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
    idTypeSignalement: string | null;
    idUrgence: string | null;
    idRisques: string[];
};


export type QualificationRequest = {
    idTypeSignalement: string;
    idUrgence: string;
    idRisques: string[];
};
