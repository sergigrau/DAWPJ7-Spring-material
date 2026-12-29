package edu.fje.daw2.exercicis.ex10crud;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Costat "molts": té la clau forana i és qui mana en la relació.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Entity
public class Alumne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    private int nota;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curs_id")
    private Curs curs;

    protected Alumne() {
    }

    public Alumne(String nom, int nota) {
        this.nom = nom;
        this.nota = nota;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public Curs getCurs() {
        return curs;
    }

    void setCurs(Curs curs) {
        this.curs = curs;
    }
}
