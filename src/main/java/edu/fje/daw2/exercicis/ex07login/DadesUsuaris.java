package edu.fje.daw2.exercicis.ex07login;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea els usuaris de prova la primera vegada, amb la contrasenya de DEMO_PASSWORD.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Component
public class DadesUsuaris implements ApplicationRunner {

    private final UsuariRepository usuaris;
    private final PasswordEncoder codificador;
    private final String contrasenya;

    public DadesUsuaris(UsuariRepository usuaris, PasswordEncoder codificador,
                        @Value("${app.demo.contrasenya}") String contrasenya) {
        this.usuaris = usuaris;
        this.codificador = codificador;
        this.contrasenya = contrasenya;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuaris.count() > 0) {
            return;
        }
        if (contrasenya.isBlank()) {
            throw new IllegalStateException("Falta DEMO_PASSWORD: copia .env.example a .env");
        }
        usuaris.save(new Usuari("anna", codificador.encode(contrasenya), Rol.USER));
        usuaris.save(new Usuari("joan", codificador.encode(contrasenya), Rol.USER));
        usuaris.save(new Usuari("admin", codificador.encode(contrasenya), Rol.ADMIN));
    }
}
