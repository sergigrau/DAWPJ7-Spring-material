package edu.fje.daw2.exercicis.ex07login;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public interface UsuariRepository extends JpaRepository<Usuari, Long> {

    Optional<Usuari> findByNom(String nom);
}
