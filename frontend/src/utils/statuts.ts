// À garder identique à Statuts.java (identifiant = type d'objet + "_" + code)
export const STATUTS = {
    signalement: {
        qualifie: "SIGNALEMENT_20",
        devisEnValidation: "SIGNALEMENT_30",
        depenseAutorisee: "SIGNALEMENT_40",
        interventionPlanifiee: "SIGNALEMENT_50",
        ordreMissionVise: "SIGNALEMENT_60",
    },
    devis: {
        soumisAuMaire: "DEVIS_20",
        valide: "DEVIS_30",
        refuse: "DEVIS_40",
    },
    intervention: {
        planifiee: "INTERVENTION_10",
        enCours: "INTERVENTION_20",
        realisee: "INTERVENTION_30",
        cloturee: "INTERVENTION_40",
    },
    ordreMission: {
        etabli: "ORDRE_MISSION_10",
        vise: "ORDRE_MISSION_20",
        refuse: "ORDRE_MISSION_30",
        annule: "ORDRE_MISSION_99",
    },
} as const;