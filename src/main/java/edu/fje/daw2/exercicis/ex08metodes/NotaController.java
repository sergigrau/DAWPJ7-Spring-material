package edu.fje.daw2.exercicis.ex08metodes;

import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex08/notes")
public class NotaController {

    private final NotaService servei;

    public NotaController(NotaService servei) {
        this.servei = servei;
    }

    @GetMapping
    public String meves(Principal usuari, Model model) {
        model.addAttribute("titol", "Les meves notes");
        model.addAttribute("notes", servei.de(usuari.getName()));
        return "ex08/notes";
    }

    @GetMapping("/totes")
    public String totes(Model model) {
        model.addAttribute("titol", "Totes les notes");
        model.addAttribute("notes", servei.totes());
        return "ex08/notes";
    }

    @PostMapping
    public String afegir(Principal usuari, @RequestParam @NotBlank String text) {
        servei.afegir(usuari.getName(), text);
        return "redirect:/ex08/notes";
    }

    @PostMapping("/{id}/esborrar")
    public String esborrar(@PathVariable long id) {
        servei.esborrar(id);
        return "redirect:/ex08/notes";
    }
}
