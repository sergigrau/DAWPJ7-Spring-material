package edu.fje.daw2.exercicis.ex12sessio;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Amb @SessionScope, Spring crea un carretó diferent per a cada sessió.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Component
@SessionScope
public class Carreto implements Serializable {

    /**
     * @version 3.0 - 29/12/2026
     * @author sergi.grau@fje.edu
     */
    public record Linia(Producte producte, int unitats, BigDecimal importTotal) {
    }

    private final Map<Producte, Integer> unitats = new ConcurrentHashMap<>();

    public void afegir(Producte producte) {
        unitats.merge(producte, 1, Integer::sum);
    }

    public void buidar() {
        unitats.clear();
    }

    public List<Linia> linies() {
        return Arrays.stream(Producte.values())
                .filter(unitats::containsKey)
                .map(p -> {
                    int n = unitats.get(p);
                    return new Linia(p, n, p.getPreu().multiply(BigDecimal.valueOf(n)));
                })
                .toList();
    }

    public BigDecimal subtotal() {
        return linies().stream().map(Linia::importTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
