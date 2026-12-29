package edu.fje.daw2.exercicis.ex04jpa;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * Exercici 4: repositoris JPA, consultes i paginació.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
public class LlibreController {

    private static final int MIDA_PAGINA = 3;

    private final LlibreRepository llibres;

    public LlibreController(LlibreRepository llibres) {
        this.llibres = llibres;
    }

    @GetMapping("/ex04/llibres")
    public String llistar(@RequestParam(defaultValue = "") String titol,
                          @RequestParam(defaultValue = "0") int pagina,
                          Model model) {
        PageRequest peticio = PageRequest.of(Math.max(pagina, 0), MIDA_PAGINA, Sort.by("titol"));
        model.addAttribute("titol", titol);
        model.addAttribute("pagina", llibres.findByTitolContainingIgnoreCase(titol, peticio));
        return "ex04/llibres";
    }

    @GetMapping("/api/ex04/estadistiques")
    @ResponseBody
    public List<EstadisticaAutor> estadistiques() {
        return llibres.comptarPerAutor();
    }
}
