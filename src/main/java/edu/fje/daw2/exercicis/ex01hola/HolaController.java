package edu.fje.daw2.exercicis.ex01hola;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Exercici 1: un controlador rep la petició, omple el model i tria la vista.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex01")
public class HolaController {

    /**
     * @version 3.0 - 29/12/2026
     * @author sergi.grau@fje.edu
     */
    public record Fila(int a, int b, int resultat) {
    }

    // /ex01/hola?nom=Anna  -> el paràmetre arriba a la query string
    @GetMapping("/hola")
    public String hola(@RequestParam(defaultValue = "món") String nom, Model model) {
        model.addAttribute("nom", nom);
        return "ex01/hola"; // templates/ex01/hola.html
    }

    // /ex01/taula/7  -> el paràmetre forma part del camí
    @GetMapping("/taula/{numero}")
    public String taula(@PathVariable int numero, Model model) {
        List<Fila> files = IntStream.rangeClosed(1, 10)
                .mapToObj(i -> new Fila(numero, i, numero * i))
                .toList();
        model.addAttribute("numero", numero);
        model.addAttribute("files", files);
        return "ex01/taula";
    }
}
