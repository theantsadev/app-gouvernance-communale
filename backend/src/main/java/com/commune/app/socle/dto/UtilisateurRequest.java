package com.commune.app.socle.dto;

public record UtilisateurRequest(LoginRequest login, InfoPersonnelle infoPersonnelle, String idRole, String idService) {

}
