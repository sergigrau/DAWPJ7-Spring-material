package edu.fje.daw2.exercicis.ex02formulari;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Dades del formulari. Les regles de validació són al costat de cada camp.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public class AlumneForm {

    @NotBlank(message = "El nom és obligatori")
    @Size(max = 50, message = "El nom no pot superar els 50 caràcters")
    private String nom;

    @NotBlank(message = "El correu és obligatori")
    @Email(message = "El correu no és vàlid")
    private String correu;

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

    public String getCorreu() {
        return correu;
    }

    public void setCorreu(String correu) {
        this.correu = correu;
    }

    public Integer getNota() {
        return nota;
    }

    public void setNota(Integer nota) {
        this.nota = nota;
    }
}
