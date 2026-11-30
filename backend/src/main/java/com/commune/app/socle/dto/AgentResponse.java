package com.commune.app.socle.dto;

import com.commune.app.socle.entity.Agent;
import com.commune.app.socle.entity.Fkt;

// Métier : fiche agent retournée par l'API (liste et consultation).
public record AgentResponse(
        String idAgent,
        String matricule,
        String nom,
        String prenom,
        String fonction,
        String telephone,
        boolean disponible,
        boolean actif,
        String idService,
        String nomService,
        String idFkt,
        String nomFkt,
        String idUtilisateur) {

    public static AgentResponse fromEntity(Agent agent) {
        Fkt fkt = agent.getFkt();
        return new AgentResponse(
                agent.getIdAgent(),
                agent.getMatricule(),
                agent.getNom(),
                agent.getPrenom(),
                agent.getFonction(),
                agent.getTelephone(),
                agent.isDisponible(),
                agent.isActif(),
                agent.getService().getIdService(),
                agent.getService().getNom(),
                fkt == null ? null : fkt.getIdFkt(),
                fkt == null ? null : fkt.getNom(),
                agent.getIdUtilisateur());
    }
}