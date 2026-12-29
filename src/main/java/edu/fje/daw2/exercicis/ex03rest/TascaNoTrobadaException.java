package edu.fje.daw2.exercicis.ex03rest;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public class TascaNoTrobadaException extends RuntimeException {

    public TascaNoTrobadaException(long id) {
        super("No existeix la tasca " + id);
    }
}
