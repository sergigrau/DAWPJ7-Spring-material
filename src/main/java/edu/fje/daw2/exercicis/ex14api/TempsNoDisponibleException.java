package edu.fje.daw2.exercicis.ex14api;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public class TempsNoDisponibleException extends RuntimeException {

    public TempsNoDisponibleException(Throwable causa) {
        super("El servei del temps no està disponible", causa);
    }
}
