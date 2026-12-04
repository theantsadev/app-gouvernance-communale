package com.commune.app.signalement.entity;

import java.io.Serializable;
import java.util.Objects;

public class SignalementPersonneId implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idSignalement;
    private String idPersonne;
    private String role;

    public SignalementPersonneId() {
    }

    public SignalementPersonneId(String idSignalement, String idPersonne, String role) {
        this.idSignalement = idSignalement;
        this.idPersonne = idPersonne;
        this.role = role;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof SignalementPersonneId that)) {
            return false;
        }
        return Objects.equals(idSignalement, that.idSignalement)
                && Objects.equals(idPersonne, that.idPersonne)
                && Objects.equals(role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSignalement, idPersonne, role);
    }
}
