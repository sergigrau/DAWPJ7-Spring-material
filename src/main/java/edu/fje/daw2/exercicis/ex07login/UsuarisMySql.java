package edu.fje.daw2.exercicis.ex07login;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Explica a Spring Security com trobar un usuari a la nostra base de dades.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class UsuarisMySql implements UserDetailsService {

    private final UsuariRepository usuaris;

    public UsuarisMySql(UsuariRepository usuaris) {
        this.usuaris = usuaris;
    }

    @Override
    public UserDetails loadUserByUsername(String nom) {
        Usuari usuari = usuaris.findByNom(nom)
                .orElseThrow(() -> new UsernameNotFoundException("Usuari desconegut"));
        return User.withUsername(usuari.getNom())
                .password(usuari.getHashContrasenya())
                .roles(usuari.getRol().name()) // roles("ADMIN") crea l'autoritat ROLE_ADMIN
                .build();
    }
}
