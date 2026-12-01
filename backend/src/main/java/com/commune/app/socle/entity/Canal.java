package com.commune.app.socle.entity;

import com.commune.app.commun.Desactivable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CANAL")
public class Canal extends Desactivable {

    @Id
    @Column(name = "id_canal", length = 20)
    private String idCanal;

    @Column(name = "libelle", nullable = false, length = 100)
    private String libelle;

    protected Canal() {
    }

    public Canal(String idCanal, String libelle) {
        this.idCanal = idCanal;
        this.libelle = libelle;
    }

    public String getIdCanal() {
        return idCanal;
    }

    public String getLibelle() {
        return libelle;
    }
}
