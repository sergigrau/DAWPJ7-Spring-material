package edu.fje.daw2.exercicis.ex06mongo;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exercici 6: documents, consultes i agregacions amb MongoDB.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@RestController
@RequestMapping("/api/ex06/ressenyes")
public class RessenyaController {

    private final RessenyaRepository ressenyes;

    public RessenyaController(RessenyaRepository ressenyes) {
        this.ressenyes = ressenyes;
    }

    @GetMapping
    public List<Ressenya> llistar(@RequestParam(defaultValue = "1") int minim) {
        return ressenyes.findByPuntuacioGreaterThanEqual(minim);
    }

    @GetMapping(params = "etiqueta")
    public List<Ressenya> perEtiqueta(@RequestParam String etiqueta) {
        return ressenyes.findByEtiquetesContaining(etiqueta);
    }

    @GetMapping("/mitjanes")
    public List<MitjanaLlibre> mitjanes() {
        return ressenyes.mitjanesPerLlibre();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Ressenya crear(@Valid @RequestBody RessenyaPeticio p) {
        List<String> etiquetes = p.etiquetes() == null ? List.of() : p.etiquetes();
        // Amb id null, MongoDB en genera un
        return ressenyes.save(new Ressenya(null, p.llibre(), p.puntuacio(), p.comentari(), etiquetes));
    }
}
