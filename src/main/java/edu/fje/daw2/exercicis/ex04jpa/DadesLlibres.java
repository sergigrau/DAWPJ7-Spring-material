package edu.fje.daw2.exercicis.ex04jpa;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Dades inicials: s'executa en arrencar i només omple la base de dades si és buida.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Component
public class DadesLlibres implements ApplicationRunner {

    private final AutorRepository autors;
    private final LlibreRepository llibres;

    public DadesLlibres(AutorRepository autors, LlibreRepository llibres) {
        this.autors = autors;
        this.llibres = llibres;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (llibres.count() > 0) {
            return;
        }
        Autor rodoreda = autors.save(new Autor("Mercè Rodoreda"));
        Autor calders = autors.save(new Autor("Pere Calders"));
        Autor catala = autors.save(new Autor("Víctor Català"));
        llibres.saveAll(List.of(
                new Llibre("La plaça del Diamant", 1962, 3, rodoreda),
                new Llibre("Mirall trencat", 1974, 1, rodoreda),
                new Llibre("Aloma", 1938, 2, rodoreda),
                new Llibre("Cròniques de la veritat oculta", 1955, 2, calders),
                new Llibre("Solitud", 1905, 0, catala)));
    }
}
