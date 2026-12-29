package edu.fje.daw2.exercicis.ex13fitxers;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.util.UUID;

/**
 * A MySQL només hi ha la fitxa. El contingut és al disc, amb l'id com a nom.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Entity
public class Fitxer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipusFitxer tipus;

    private long mida;

    protected Fitxer() {
    }

    public Fitxer(String nom, TipusFitxer tipus, long mida) {
        this.nom = nom;
        this.tipus = tipus;
        this.mida = mida;
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public TipusFitxer getTipus() {
        return tipus;
    }

    public long getMida() {
        return mida;
    }
}
