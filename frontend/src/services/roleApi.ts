import type { PermissionResponse } from "../types/permission";
import type { RoleResponse } from "../types/role";
import { creerApiRessource } from "./resourceApi";

const rolesApi = creerApiRessource("/api/socle/roles");

// Intégration : récupère tous les rôles depuis l'API.
export async function getAllRoles(): Promise<RoleResponse[]> {
    return rolesApi.fetch<RoleResponse[]>();
}

// Intégration : récupère les permissions associées à un rôle depuis l'API.
export async function getPermissionsByRoleId(roleId: string): Promise<PermissionResponse[]> {
    return rolesApi.fetch<PermissionResponse[]>(`${roleId}/permissions`);
}
