package edu.fje.daw2.exercicis.ex10crud;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.util.ArrayList;
import java.util.List;

/**
 * Costat "un" de la relació: un curs té molts alumnes.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Entity
public class Curs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    // mappedBy: la clau forana és a la taula alumne, al camp "curs".
    // cascade: desar o esborrar el curs desa o esborra també els seus alumnes.
    // orphanRemoval: treure un alumne de la llista l'esborra de la base de dades.
    @OneToMany(mappedBy = "curs", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nom")
    private List<Alumne> alumnes = new ArrayList<>();

    protected Curs() {
    }

    public Curs(String nom) {
        this.nom = nom;
    }

    // Aquests dos mètodes mantenen sincronitzats els dos costats de la relació
    public void afegir(Alumne alumne) {
        alumnes.add(alumne);
        alumne.setCurs(this);
    }

    public void treure(Alumne alumne) {
        alumnes.remove(alumne);
        alumne.setCurs(null);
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

    public List<Alumne> getAlumnes() {
        return alumnes;
    }
}
