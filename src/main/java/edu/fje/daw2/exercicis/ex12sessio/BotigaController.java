package edu.fje.daw2.exercicis.ex12sessio;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Exercici 12: dades a la sessió (servidor) i en una galeta (navegador).
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex12/botiga")
public class BotigaController {

    // El controlador és únic, però aquest objecte és un intermediari:
    // cada crida arriba al carretó de la sessió actual.
    private final Carreto carreto;

    public BotigaController(Carreto carreto) {
        this.carreto = carreto;
    }

    @GetMapping
    public String botiga(@CookieValue(defaultValue = "clar") String tema, Model model) {
        BigDecimal subtotal = carreto.subtotal();
        model.addAttribute("productes", Producte.values());
        model.addAttribute("linies", carreto.linies());
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("total", CalculadoraPreus.total(subtotal));
        // Una galeta la pot modificar l'usuari: només s'accepten els valors coneguts
        model.addAttribute("fosc", "fosc".equals(tema));
        return "ex12/botiga";
    }

    @PostMapping("/afegir")
    public String afegir(@RequestParam Producte producte) {
        carreto.afegir(producte);
        return "redirect:/ex12/botiga";
    }

    @PostMapping("/buidar")
    public String buidar() {
        carreto.buidar();
        return "redirect:/ex12/botiga";
    }

    @PostMapping("/tema")
    public String tema(@RequestParam boolean fosc, HttpServletResponse resposta) {
        ResponseCookie galeta = ResponseCookie.from("tema", fosc ? "fosc" : "clar")
                .path("/ex12")
                .maxAge(Duration.ofDays(30)) // sobreviu encara que es tanqui el navegador
                .httpOnly(true)              // JavaScript no la pot llegir
                .sameSite("Lax")
                .build();
        resposta.addHeader(HttpHeaders.SET_COOKIE, galeta.toString());
        return "redirect:/ex12/botiga";
    }
}
