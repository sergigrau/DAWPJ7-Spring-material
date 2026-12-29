package edu.fje.daw2.exercicis.ex07login;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex07")
public class SeguretatController {

    private final UsuariRepository usuaris;

    public SeguretatController(UsuariRepository usuaris) {
        this.usuaris = usuaris;
    }

    // Només mostra el formulari: el POST el processa Spring Security
    @GetMapping("/login")
    public String login() {
        return "ex07/login";
    }

    @GetMapping("/privat")
    public String privat(Principal usuari, Model model) {
        model.addAttribute("nom", usuari.getName());
        return "ex07/privat";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        model.addAttribute("usuaris", usuaris.findAll());
        return "ex07/admin";
    }
}
