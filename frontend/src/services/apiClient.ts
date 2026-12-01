import type { ApiError } from "../types/api";
import { obtenirSession, supprimerSession } from "./sessionStorage";

const apiUrl = import.meta.env.VITE_API_URL;

if (!apiUrl) {
    throw new Error("La variable VITE_API_URL est obligatoire.");
}

// Intégration : envoie la requête avec le jeton et lève l'erreur de l'API si la réponse échoue
async function envoyerRequete(chemin: string, options: RequestInit): Promise<Response> {
    const jeton = obtenirSession()?.token;
    const response = await fetch(`${apiUrl}${chemin}`, {
        ...options,
        headers: {
            // un FormData fixe lui-même son Content-Type (multipart avec sa limite)
            ...(options.body instanceof FormData ? {} : { "Content-Type": "application/json" }),
            ...(jeton ? { Authorization: `Bearer ${jeton}` } : {}),
            ...options.headers,
        },
    });

    if (response.status === 401) {
        supprimerSession();
    }

    if (response.ok) {
        return response;
    }

    const erreur = await response.json().catch(() => null) as ApiError | null;
    if (erreur?.code && erreur.message) {
        throw erreur;
    }
    throw {
        code: "ERREUR_RESEAU",
        message: "La connexion au serveur est impossible.",
    } satisfies ApiError;
}

export async function apiFetch<T>(
    chemin: string,
    options: RequestInit = {},
): Promise<T> {
    const response = await envoyerRequete(chemin, options);
    if (response.status === 204) {
        return undefined as T;
    }
    return response.json() as Promise<T>;
}

// Intégration : télécharge un fichier avec le jeton (un simple lien ne peut pas l'envoyer)
export async function apiFetchBlob(
    chemin: string,
    options: RequestInit = {},
): Promise<Blob> {
    const response = await envoyerRequete(chemin, options);
    return response.blob();
}