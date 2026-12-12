// À garder identique à Statuts.java (identifiant = type d'objet + "_" + code)
export const STATUTS = {
    signalement: {
        qualifie: "SIGNALEMENT_20",
        devisEnValidation: "SIGNALEMENT_30",
        depenseAutorisee: "SIGNALEMENT_40",
    },
    devis: {
        soumisAuMaire: "DEVIS_20",
        valide: "DEVIS_30",
        refuse: "DEVIS_40",
    },
} as const;