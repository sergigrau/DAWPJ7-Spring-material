package edu.fje.daw2.exercicis.ex08metodes;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Exercici 8: les regles protegeixen el servei, es cridi des d'on es cridi.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service("notaService")
public class NotaService {

    private final Map<Long, Nota> notes = new ConcurrentSkipListMap<>();
    private final AtomicLong comptador = new AtomicLong();

    @PreAuthorize("#propietari == authentication.name")
    public Nota afegir(String propietari, String text) {
        Nota nota = new Nota(comptador.incrementAndGet(), propietari, text);
        notes.put(nota.id(), nota);
        return nota;
    }

    @PreAuthorize("#propietari == authentication.name")
    public List<Nota> de(String propietari) {
        return notes.values().stream().filter(n -> n.propietari().equals(propietari)).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<Nota> totes() {
        return List.copyOf(notes.values());
    }

    // Pot esborrar-la l'administrador o qui l'ha escrita
    @PreAuthorize("hasRole('ADMIN') or @notaService.esPropietari(#id, authentication.name)")
    public void esborrar(long id) {
        notes.remove(id);
    }

    public boolean esPropietari(long id, String nom) {
        Nota nota = notes.get(id);
        return nota != null && nota.propietari().equals(nom);
    }
}
