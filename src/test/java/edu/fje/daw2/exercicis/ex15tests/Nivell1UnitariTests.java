package edu.fje.daw2.exercicis.ex15tests;

import edu.fje.daw2.exercicis.ex12sessio.CalculadoraPreus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Nivell 1: només JUnit. Sense Spring, tarda mil·lisegons.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Nivell1UnitariTests {

    @Test
    @DisplayName("A partir de 50 euros aplica el 10 % de descompte")
    void aplicaElDescompte() {
        // Preparar
        BigDecimal subtotal = new BigDecimal("80.00");
        // Executar
        BigDecimal total = CalculadoraPreus.total(subtotal);
        // Comprovar
        assertEquals(new BigDecimal("72.00"), total);
    }

    // Els errors solen ser als límits: just abans, just al límit i just després
    @ParameterizedTest(name = "{0} euros -> {1} euros")
    @CsvSource({"0, 0.00", "49.99, 49.99", "50, 45.00", "50.01, 45.01"})
    void provaElsLimits(BigDecimal subtotal, BigDecimal esperat) {
        assertEquals(esperat, CalculadoraPreus.total(subtotal));
    }

    @Test
    void rebutjaImportsNegatius() {
        assertThrows(IllegalArgumentException.class, () -> CalculadoraPreus.total(new BigDecimal("-1")));
    }
}
