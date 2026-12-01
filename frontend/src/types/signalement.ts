export type PersonneResponse = {
    idPersonne: string;
    nom: string;
    prenom: string | null;
    telephone: string | null;
};

export type DemandeurRequest =
    | {
        idPersonne: string;
        nom?: string;
        prenom?: string | null;
        telephone?: string | null;
    }
    | {
        idPersonne: null;
        nom: string;
        prenom: string | null;
        telephone: string | null;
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
};
