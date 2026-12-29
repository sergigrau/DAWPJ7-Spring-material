package edu.fje.daw2.exercicis.ex12sessio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Regles de preu. No depèn de Spring, i per això és molt fàcil de provar (exercici 15).
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public final class CalculadoraPreus {

    private static final BigDecimal MINIM_DESCOMPTE = new BigDecimal("50");
    private static final BigDecimal FACTOR_DESCOMPTE = new BigDecimal("0.90");

    private CalculadoraPreus() {
    }

    /** A partir de 50 euros s'aplica un 10 % de descompte. */
    public static BigDecimal total(BigDecimal subtotal) {
        if (subtotal.signum() < 0) {
            throw new IllegalArgumentException("El subtotal no pot ser negatiu");
        }
        BigDecimal total = subtotal.compareTo(MINIM_DESCOMPTE) >= 0
                ? subtotal.multiply(FACTOR_DESCOMPTE)
                : subtotal;
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
