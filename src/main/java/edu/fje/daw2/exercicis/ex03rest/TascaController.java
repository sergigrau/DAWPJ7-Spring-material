package edu.fje.daw2.exercicis.ex03rest;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Exercici 3: API REST. Els objectes retornats es converteixen a JSON, no a una vista.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@RestController
@RequestMapping("/api/ex03/tasques")
public class TascaController {

    private final TascaService servei;

    public TascaController(TascaService servei) {
        this.servei = servei;
    }

    @GetMapping
    public List<Tasca> totes() {
        return servei.totes();
    }

    @GetMapping("/{id}")
    public Tasca una(@PathVariable long id) {
        return servei.una(id);
    }

    @PostMapping
    public ResponseEntity<Tasca> crear(@Valid @RequestBody TascaPeticio peticio) {
        Tasca tasca = servei.crear(peticio);
        // 201 Created amb la capçalera Location del recurs nou
        return ResponseEntity.created(URI.create("/api/ex03/tasques/" + tasca.id())).body(tasca);
    }

    @PutMapping("/{id}")
    public Tasca modificar(@PathVariable long id, @Valid @RequestBody TascaPeticio peticio) {
        return servei.modificar(id, peticio);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void esborrar(@PathVariable long id) {
        servei.esborrar(id);
    }
}
