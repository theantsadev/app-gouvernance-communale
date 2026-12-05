import type { PointGeographique } from "../types/point";

// Intégration : convertit une valeur de formulaire en chaîne latitude,longitude.
export const pointVersTexte = (point: PointGeographique | null): string =>
    point ? `${point.latitude.toFixed(6)},${point.longitude.toFixed(6)}` : "";

export const texteVersPoint = (texte: string): PointGeographique | null => {
    const parties = texte.split(",");
    if (parties.length !== 2) return null;
    const [latitude, longitude] = parties.map(Number);
    return Number.isFinite(latitude) && Number.isFinite(longitude) ? { latitude, longitude } : null;
};
