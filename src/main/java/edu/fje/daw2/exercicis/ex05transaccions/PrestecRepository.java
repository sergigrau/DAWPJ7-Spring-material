package edu.fje.daw2.exercicis.ex05transaccions;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public interface PrestecRepository extends JpaRepository<Prestec, Long> {

    @EntityGraph(attributePaths = "llibre")
    List<Prestec> findAllByOrderByIdDesc();
}
