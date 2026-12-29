package edu.fje.daw2.exercicis.ex10crud;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * El formulari no és l'entitat: així l'usuari només pot canviar aquests camps.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public class MatriculaForm {

    @NotBlank(message = "El nom de l'alumne és obligatori")
    @Size(max = 100, message = "El nom no pot superar els 100 caràcters")
    private String nom;

    @NotNull(message = "La nota és obligatòria")
    @Min(value = 0, message = "La nota mínima és 0")
    @Max(value = 10, message = "La nota màxima és 10")
    private Integer nota;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getNota() {
        return nota;
    }

    public void setNota(Integer nota) {
        this.nota = nota;
    }
}
