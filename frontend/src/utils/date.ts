// Affichage : valeur d'un champ datetime-local pour l'instant présent (heure locale du navigateur)
export const maintenantPourInput = (): string => {
    const maintenant = new Date();
    maintenant.setMinutes(maintenant.getMinutes() - maintenant.getTimezoneOffset());
    return maintenant.toISOString().slice(0, 16);
};