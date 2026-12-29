package edu.fje.daw2.exercicis.ex06mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Un document pot contenir llistes directament, sense cap taula addicional.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Document("ressenyes")
public record Ressenya(@Id String id, String llibre, int puntuacio, String comentari, List<String> etiquetes) {
}
