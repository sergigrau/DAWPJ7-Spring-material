package edu.fje.daw2.exercicis.ex13fitxers;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public interface FitxerRepository extends JpaRepository<Fitxer, UUID> {
}
