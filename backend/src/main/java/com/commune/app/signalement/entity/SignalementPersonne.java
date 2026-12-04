package com.commune.app.signalement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

@Entity
@Table(name = "SIGNALEMENT_PERSONNE")
@IdClass(SignalementPersonneId.class)
public class SignalementPersonne {

    @Id
    @Column(name = "id_signalement", length = 20)
    private String idSignalement;

    @Id
    @Column(name = "id_personne", length = 20)
    private String idPersonne;

    @Id
    @Column(name = "role", length = 50)
    private String role;

    protected SignalementPersonne() {
    }

    public SignalementPersonne(String idSignalement, String idPersonne, String role) {
        this.idSignalement = idSignalement;
        this.idPersonne = idPersonne;
        this.role = role;
    }
}
