package edu.fje.daw2.exercicis.ex10crud;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public interface CursRepository extends JpaRepository<Curs, Long> {

    @EntityGraph(attributePaths = "alumnes")
    List<Curs> findAllByOrderByNom();

    // Carrega el curs i els alumnes en una sola consulta
    @EntityGraph(attributePaths = "alumnes")
    Optional<Curs> findAmbAlumnesById(Long id);
}
