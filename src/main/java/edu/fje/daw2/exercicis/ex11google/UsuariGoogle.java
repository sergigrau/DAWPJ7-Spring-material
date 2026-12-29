package edu.fje.daw2.exercicis.ex11google;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * L'id és el "sub" de Google: no canvia mai, encara que canviï el correu.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Document("usuaris_google")
public record UsuariGoogle(@Id String id, String correu, String nom, Instant darrerAcces) {
}
