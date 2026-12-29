package edu.fje.daw2.exercicis.ex14api;

/**
 * Llista tancada: l'usuari tria una ciutat, però mai la URL que cridarà el servidor.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public enum Ciutat {

    BARCELONA("Barcelona", 41.39, 2.17),
    GIRONA("Girona", 41.98, 2.82),
    LLEIDA("Lleida", 41.62, 0.63),
    TARRAGONA("Tarragona", 41.12, 1.25);

    private final String nom;
    private final double latitud;
    private final double longitud;

    Ciutat(String nom, double latitud, double longitud) {
        this.nom = nom;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public String getNom() {
        return nom;
    }

    public double getLatitud() {
        return latitud;
    }

    public double getLongitud() {
        return longitud;
    }
}
