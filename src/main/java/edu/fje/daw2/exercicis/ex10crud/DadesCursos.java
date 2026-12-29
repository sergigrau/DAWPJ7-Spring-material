package edu.fje.daw2.exercicis.ex10crud;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Component
public class DadesCursos implements ApplicationRunner {

    private final CursRepository cursos;

    public DadesCursos(CursRepository cursos) {
        this.cursos = cursos;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (cursos.count() > 0) {
            return;
        }
        Curs daw = new Curs("DAW2");
        daw.afegir(new Alumne("Marta", 9));
        daw.afegir(new Alumne("Pol", 7));
        cursos.save(daw); // cascade desa també els dos alumnes
        cursos.save(new Curs("DAM2"));
    }
}
