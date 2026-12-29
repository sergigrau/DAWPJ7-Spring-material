package edu.fje.daw2.exercicis.ex10crud;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Exercici 10: crear, llegir, modificar i esborrar (CRUD) amb una relació bidireccional.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
@Transactional
public class CursService {

    private final CursRepository cursos;

    public CursService(CursRepository cursos) {
        this.cursos = cursos;
    }

    @Transactional(readOnly = true)
    public List<Curs> tots() {
        return cursos.findAllByOrderByNom();
    }

    @Transactional(readOnly = true)
    public Curs un(long id) {
        return cursos.findAmbAlumnesById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public Alumne alumne(long cursId, long alumneId) {
        return buscar(un(cursId), alumneId);
    }

    public Curs crear(String nom) {
        return cursos.save(new Curs(nom));
    }

    public void reanomenar(long id, String nom) {
        un(id).setNom(nom); // JPA detecta el canvi: no cal save()
    }

    public void esborrar(long id) {
        cursos.delete(un(id)); // cascade esborra també els alumnes
    }

    public void matricular(long cursId, String nom, int nota) {
        un(cursId).afegir(new Alumne(nom, nota)); // cascade desa l'alumne
    }

    public void modificarAlumne(long cursId, long alumneId, String nom, int nota) {
        Alumne alumne = alumne(cursId, alumneId);
        alumne.setNom(nom);
        alumne.setNota(nota);
    }

    public void esborrarAlumne(long cursId, long alumneId) {
        Curs curs = un(cursId);
        curs.treure(buscar(curs, alumneId)); // orphanRemoval l'esborra de la taula
    }

    private Alumne buscar(Curs curs, long alumneId) {
        return curs.getAlumnes().stream()
                .filter(a -> a.getId() == alumneId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
