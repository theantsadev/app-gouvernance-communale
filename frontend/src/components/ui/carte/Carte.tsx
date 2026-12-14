import L from "leaflet";
import "leaflet/dist/leaflet.css";
import { useEffect, useRef } from "react";
import type { PointGeographique } from "../../../types/point";

// Affichage : utiliser l'adresse d'un serveur local pour travailler hors connexion.
export const URL_TUILES = "https://tile.openstreetmap.org/{z}/{x}/{y}.png";
// Affichage : centre par défaut de la commune.
const CENTRE_PAR_DEFAUT: PointGeographique = { latitude: -18.9137, longitude: 47.5361 };

type CarteProps = {
    point: PointGeographique | null;
    onChange?: (point: PointGeographique) => void;
    centre?: PointGeographique;
    zoom?: number;
    hauteur?: string;
};

// Affichage : carte avec un point. Un clic place le point, sauf en lecture seule.
const Carte = ({ point, onChange, centre = CENTRE_PAR_DEFAUT, zoom = 15, hauteur = "20rem" }: CarteProps) => {
    const conteneur = useRef<HTMLDivElement>(null);
    const carte = useRef<L.Map | null>(null);
    const marqueur = useRef<L.CircleMarker | null>(null);
    const surChangement = useRef(onChange);
    const latitude = point?.latitude ?? null;
    const longitude = point?.longitude ?? null;

    useEffect(() => {
        surChangement.current = onChange;
    });

    // Affichage : le centre et le point de départ sont lus à la création de la carte.
    useEffect(() => {
        if (!conteneur.current) return;
        const depart = latitude !== null && longitude !== null ? { latitude, longitude } : centre;
        const instance = L.map(conteneur.current).setView([depart.latitude, depart.longitude], zoom);
        L.tileLayer(URL_TUILES, { maxZoom: 19, attribution: "© OpenStreetMap" }).addTo(instance);
        if (surChangement.current) {
            instance.getContainer().style.cursor = "crosshair";
        }
        instance.on("click", (event: L.LeafletMouseEvent) =>
            surChangement.current?.({ latitude: event.latlng.lat, longitude: event.latlng.lng }));
        carte.current = instance;
        return () => {
            instance.remove();
            carte.current = null;
            marqueur.current = null;
        };
    }, []);

    // Affichage : le cercle évite les images d'icône que Vite ne trouve pas.
    useEffect(() => {
        const instance = carte.current;
        if (!instance) return;
        marqueur.current?.remove();
        marqueur.current = null;
        if (latitude !== null && longitude !== null) {
            marqueur.current = L.circleMarker([latitude, longitude], { radius: 9 }).addTo(instance);
        }
    }, [latitude, longitude]);

    return (
        <div
            ref={conteneur}
            role="application"
            aria-label="Carte"
            style={{ height: hauteur, width: "100%", isolation: "isolate" }}
        />
    );
};

export default Carte;
