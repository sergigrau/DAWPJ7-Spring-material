package edu.fje.daw2.exercicis.ex02formulari;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Desa els alumnes en memòria: es perden quan s'atura l'aplicació.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class AlumneService {

    // El servei és únic per a tota l'aplicació i el comparteixen totes les peticions
    private final List<AlumneForm> alumnes = new CopyOnWriteArrayList<>();

    public void afegir(AlumneForm alumne) {
        alumnes.add(alumne);
    }

    public List<AlumneForm> tots() {
        return List.copyOf(alumnes);
    }
}
