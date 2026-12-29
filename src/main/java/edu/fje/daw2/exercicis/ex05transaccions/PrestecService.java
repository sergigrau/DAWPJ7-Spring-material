package edu.fje.daw2.exercicis.ex05transaccions;

import edu.fje.daw2.exercicis.ex04jpa.Llibre;
import edu.fje.daw2.exercicis.ex04jpa.LlibreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Exercici 5: dues operacions que s'han de fer totes o cap.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class PrestecService {

    private final LlibreRepository llibres;
    private final PrestecRepository prestecs;

    public PrestecService(LlibreRepository llibres, PrestecRepository prestecs) {
        this.llibres = llibres;
        this.prestecs = prestecs;
    }

    @Transactional
    public Prestec prestar(long llibreId, String soci) {
        Llibre llibre = llibres.findById(llibreId)
                .orElseThrow(() -> new IllegalStateException("No existeix el llibre " + llibreId));
        // Es desa el préstec ABANS de comprovar l'estoc, expressament:
        // si prestar() falla, la transacció desfà també aquest insert.
        Prestec prestec = prestecs.save(new Prestec(llibre, soci, LocalDate.now()));
        llibre.prestar(); // no cal save(): JPA detecta el canvi en acabar la transacció
        return prestec;
    }
}
