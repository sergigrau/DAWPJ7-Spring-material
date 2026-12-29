package edu.fje.daw2.exercicis.ex10crud;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public class CursForm {

    @NotBlank(message = "El nom del curs és obligatori")
    @Size(max = 100, message = "El nom no pot superar els 100 caràcters")
    private String nom;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
