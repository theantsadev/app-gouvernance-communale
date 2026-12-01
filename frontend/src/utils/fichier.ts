export const TAILLE_MAX_PIECE_JOINTE = 10 * 1024 * 1024;   // identique à la limite du back
export const TYPES_PIECE_JOINTE = ".pdf,.jpg,.jpeg,.png";

// Affichage : taille lisible (o, Ko, Mo)
export const formaterTaille = (octets: number): string => {
    if (octets < 1024) return `${octets} o`;
    if (octets < 1024 * 1024) return `${Math.round(octets / 1024)} Ko`;
    return `${(octets / (1024 * 1024)).toFixed(1)} Mo`;
};

// Intégration : propose le fichier téléchargé à l'utilisateur sous son nom d'origine
export const enregistrerFichier = (contenu: Blob, nom: string) => {
    const url = URL.createObjectURL(contenu);
    const lien = document.createElement("a");
    lien.href = url;
    lien.download = nom;
    document.body.appendChild(lien);
    lien.click();
    lien.remove();
    URL.revokeObjectURL(url);
};