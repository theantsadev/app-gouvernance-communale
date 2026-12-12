import { apiFetch, apiFetchBlob } from "./apiClient";

export function creerApiRessource(baseApi: string) {
    const base = baseApi.replace(/\/+$/, "");
    const cheminComplet = (chemin: string) => {
        if (!chemin) {
            return base;
        }
        if (chemin.startsWith("?")) {
            return `${base}${chemin}`;
        }
        return `${base}/${chemin.replace(/^\/+/, "")}`;
    };

    return {
        fetch<T>(chemin = "", options: RequestInit = {}): Promise<T> {
            return apiFetch<T>(cheminComplet(chemin), options);
        },
        fetchBlob(chemin = "", options: RequestInit = {}): Promise<Blob> {
            return apiFetchBlob(cheminComplet(chemin), options);
        },
    };
}
