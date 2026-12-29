package edu.fje.daw2.exercicis.ex03rest;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class TascaService {

    private final Map<Long, Tasca> tasques = new ConcurrentSkipListMap<>();
    private final AtomicLong comptador = new AtomicLong();

    public List<Tasca> totes() {
        return List.copyOf(tasques.values());
    }

    public Tasca una(long id) {
        Tasca tasca = tasques.get(id);
        if (tasca == null) {
            throw new TascaNoTrobadaException(id);
        }
        return tasca;
    }

    public Tasca crear(TascaPeticio peticio) {
        Tasca tasca = new Tasca(comptador.incrementAndGet(), peticio.titol(), peticio.feta());
        tasques.put(tasca.id(), tasca);
        return tasca;
    }

    public Tasca modificar(long id, TascaPeticio peticio) {
        Tasca nova = new Tasca(id, peticio.titol(), peticio.feta());
        if (tasques.replace(id, nova) == null) {
            throw new TascaNoTrobadaException(id);
        }
        return nova;
    }

    public void esborrar(long id) {
        if (tasques.remove(id) == null) {
            throw new TascaNoTrobadaException(id);
        }
    }
}
