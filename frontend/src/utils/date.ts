// Affichage : valeur d'un champ datetime-local pour l'instant présent (heure locale du navigateur)
export const maintenantPourInput = (): string => {
    const maintenant = new Date();
    maintenant.setMinutes(maintenant.getMinutes() - maintenant.getTimezoneOffset());
    return maintenant.toISOString().slice(0, 16);
};

// Affichage : valeur d'un champ date pour aujourd'hui ("2026-12-11")
export const aujourdhuiPourInput = (): string => maintenantPourInput().slice(0, 10);

// Affichage : "2026-12-05" donne "05/12/2026".
export const formaterDate = (iso: string): string => {
    const [annee, mois, jour] = iso.slice(0, 10).split("-");
    return `${jour}/${mois}/${annee}`;
};

// Affichage : "2026-12-05T10:30:00" donne "05/12/2026 10:30".
export const formaterDateHeure = (iso: string): string => `${formaterDate(iso)} ${iso.slice(11, 16)}`;