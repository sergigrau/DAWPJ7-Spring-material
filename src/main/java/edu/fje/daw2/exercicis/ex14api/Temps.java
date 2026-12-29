package edu.fje.daw2.exercicis.ex14api;

/**
 * El nostre model, independent del format de l'API externa.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public record Temps(String ciutat, double temperatura, double vent) {
}
