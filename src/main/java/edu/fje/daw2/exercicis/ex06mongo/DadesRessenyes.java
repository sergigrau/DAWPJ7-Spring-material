package edu.fje.daw2.exercicis.ex06mongo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Component
public class DadesRessenyes implements ApplicationRunner {

    private final RessenyaRepository ressenyes;

    public DadesRessenyes(RessenyaRepository ressenyes) {
        this.ressenyes = ressenyes;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (ressenyes.count() > 0) {
            return;
        }
        ressenyes.saveAll(List.of(
                new Ressenya(null, "Solitud", 5, "Imprescindible", List.of("modernisme", "muntanya")),
                new Ressenya(null, "Solitud", 4, "Dura però molt bona", List.of("modernisme")),
                new Ressenya(null, "Aloma", 3, "Es llegeix bé", List.of("barcelona"))));
    }
}
