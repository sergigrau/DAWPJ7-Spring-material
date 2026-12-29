package edu.fje.daw2.exercicis.ex12sessio;

import java.math.BigDecimal;

/**
 * Els diners es representen amb BigDecimal: double té errors d'arrodoniment.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public enum Producte {

    LLIBRETA("Llibreta", "3.50"),
    MOTXILLA("Motxilla", "42.00"),
    RATOLI("Ratolí", "18.90");

    private final String nom;
    private final BigDecimal preu;

    Producte(String nom, String preu) {
        this.nom = nom;
        this.preu = new BigDecimal(preu);
    }

    public String getNom() {
        return nom;
    }

    public BigDecimal getPreu() {
        return preu;
    }
}
