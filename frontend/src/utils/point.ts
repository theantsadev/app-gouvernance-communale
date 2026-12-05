import type { PointGeographique } from "../types/point";

export const texteVersPoint = (texte: string): PointGeographique | null => {
    const coordonnees = texte.split(",");
    if (coordonnees.length !== 2 || coordonnees.some((coordonnee) => coordonnee.trim() === "")) return null;

    const latitude = Number(coordonnees[0]);
    const longitude = Number(coordonnees[1]);
    if (!Number.isFinite(latitude) || !Number.isFinite(longitude)) return null;

    return { latitude, longitude };
};

export const pointVersTexte = (point: PointGeographique): string =>
    `${point.latitude},${point.longitude}`;
