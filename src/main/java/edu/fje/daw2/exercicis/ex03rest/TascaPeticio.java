package edu.fje.daw2.exercicis.ex03rest;

import jakarta.validation.constraints.NotBlank;

/**
 * El client no envia mai l'id: l'assigna el servidor.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public record TascaPeticio(@NotBlank String titol, boolean feta) {
}
