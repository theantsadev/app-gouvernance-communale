// Affichage : texte saisi vers nombre (vide ou invalide = 0)
export const versNombre = (texte: string): number => {
    const nombre = Number(texte);
    return Number.isFinite(nombre) ? nombre : 0;
};

// Affichage : arrondi à 2 décimales (le back recalcule avec BigDecimal, c'est lui qui fait foi)
export const arrondir = (valeur: number): number => Math.round(valeur * 100) / 100;

export const formaterMontant = (valeur: number): string =>
    valeur.toLocaleString("fr-FR", { maximumFractionDigits: 2 });