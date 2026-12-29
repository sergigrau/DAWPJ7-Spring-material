package edu.fje.daw2.exercicis.ex15tests;

import edu.fje.daw2.exercicis.ex04jpa.Autor;
import edu.fje.daw2.exercicis.ex04jpa.Llibre;
import edu.fje.daw2.exercicis.ex04jpa.LlibreRepository;
import edu.fje.daw2.exercicis.ex05transaccions.Prestec;
import edu.fje.daw2.exercicis.ex05transaccions.PrestecRepository;
import edu.fje.daw2.exercicis.ex05transaccions.PrestecService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Nivell 2: prova un servei amb repositoris simulats, sense base de dades.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@ExtendWith(MockitoExtension.class)
class Nivell2MockitoTests {

    @Mock
    LlibreRepository llibres;
    @Mock
    PrestecRepository prestecs;
    @InjectMocks // crea el servei i li passa els dos objectes simulats
    PrestecService servei;

    @Test
    void prestarRestaUnExemplarIDesaElPrestec() {
        Llibre aloma = new Llibre("Aloma", 1938, 2, new Autor("Mercè Rodoreda"));
        when(llibres.findById(1L)).thenReturn(Optional.of(aloma));

        servei.prestar(1, "Anna");

        assertEquals(1, aloma.getExemplars());
        verify(prestecs).save(any(Prestec.class));
    }

    @Test
    void siElLlibreNoExisteixNoDesaRes() {
        when(llibres.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> servei.prestar(99, "Anna"));

        verify(prestecs, never()).save(any());
    }
}
