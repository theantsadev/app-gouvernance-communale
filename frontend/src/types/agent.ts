export type AgentResponse = {
    idAgent: string;
    matricule: string;
    nom: string;
    prenom: string;
    fonction: string;
    telephone: string | null;
    disponible: boolean;
    actif: boolean;
    idService: string;
    nomService: string;
    idFkt: string | null;
    nomFkt: string | null;
    idUtilisateur: string | null;
};

export type AgentRequest = {
    matricule: string;
    nom: string;
    prenom: string;
    fonction: string;
    telephone: string | null;
    disponible: boolean;
    idService: string;
    idFkt: string | null;
};


