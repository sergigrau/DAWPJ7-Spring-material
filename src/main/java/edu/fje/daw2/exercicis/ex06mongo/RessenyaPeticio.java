package edu.fje.daw2.exercicis.ex06mongo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public record RessenyaPeticio(
        @NotBlank String llibre,
        @Min(1) @Max(5) int puntuacio,
        String comentari,
        List<String> etiquetes) {
}
