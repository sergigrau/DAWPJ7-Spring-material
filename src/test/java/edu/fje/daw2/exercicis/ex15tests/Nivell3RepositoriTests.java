package edu.fje.daw2.exercicis.ex15tests;

import edu.fje.daw2.exercicis.ex04jpa.Autor;
import edu.fje.daw2.exercicis.ex04jpa.AutorRepository;
import edu.fje.daw2.exercicis.ex04jpa.Llibre;
import edu.fje.daw2.exercicis.ex04jpa.LlibreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Nivell 3: només arrenca la part de JPA, amb H2. Cada test es desfà en acabar.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@DataJpaTest
@ActiveProfiles("test")
class Nivell3RepositoriTests {

    @Autowired
    AutorRepository autors;
    @Autowired
    LlibreRepository llibres;

    @BeforeEach
    void preparar() {
        Autor autor = autors.save(new Autor("Montserrat Roig"));
        llibres.save(new Llibre("Ramona, adéu", 1972, 1, autor));
        llibres.save(new Llibre("El temps de les cireres", 1977, 1, autor));
    }

    @Test
    void cercaSenseDistingirMajuscules() {
        var pagina = llibres.findByTitolContainingIgnoreCase("CIRERES", PageRequest.of(0, 10));
        assertEquals(1, pagina.getTotalElements());
        assertEquals("El temps de les cireres", pagina.getContent().get(0).getTitol());
    }

    @Test
    void comptaElsLlibresDeCadaAutor() {
        var estadistiques = llibres.comptarPerAutor();
        assertEquals(1, estadistiques.size());
        assertEquals(2, estadistiques.get(0).llibres());
    }
}
