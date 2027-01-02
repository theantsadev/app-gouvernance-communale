export type ElementMenu = {
    libelle: string;
    chemin?: string;          // absent = simple groupe qui se déplie
    enfants?: ElementMenu[];  // peut contenir d'autres enfants, sans limite
};

export const menuPrincipal: ElementMenu[] = [
    { libelle: "Liste des rôles", chemin: "/roles" },

    {
        libelle: "Gestion des utilisateurs",
        enfants: [
            { libelle: "Liste des utilisateurs", chemin: "/utilisateurs" },
            { libelle: "Créer un utilisateur", chemin: "/utilisateurs/creer" },
        ],

    },

    {
        libelle: "Gestion des agents",
        enfants: [
            { libelle: "Liste des agents", chemin: "/agents" },
            { libelle: "Créer un agent", chemin: "/agents/creer" },
        ],
    },

    {
        libelle: "Gestion des signalements",
        enfants: [
            { libelle: "Liste des signalements", chemin: "/signalements" },
            { libelle: "Créer un signalement", chemin: "/signalements/creer" },
            { libelle: "Statistiques", chemin: "/statistiques/signalements" },
        ],
    },
];

// Vrai si l'élément ou l'un de ses descendants correspond à l'adresse courante
export const contientCheminActif = (element: ElementMenu, pathname: string): boolean =>
    element.chemin === pathname ||
    (element.enfants?.some((enfant) => contientCheminActif(enfant, pathname)) ?? false);