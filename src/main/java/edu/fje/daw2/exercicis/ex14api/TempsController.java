package edu.fje.daw2.exercicis.ex14api;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
public class TempsController {

    private static final Logger log = LoggerFactory.getLogger(TempsController.class);

    private final TempsService servei;

    public TempsController(TempsService servei) {
        this.servei = servei;
    }

    @GetMapping("/ex14/temps")
    public String temps(@RequestParam(required = false) Ciutat ciutat, Model model, HttpServletResponse resposta) {
        model.addAttribute("ciutats", Ciutat.values());
        if (ciutat != null) {
            try {
                model.addAttribute("temps", servei.actual(ciutat));
            } catch (TempsNoDisponibleException e) {
                // Si l'API externa falla, la nostra pàgina ha de continuar funcionant
                log.warn("No s'ha pogut consultar el temps", e);
                resposta.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                model.addAttribute("error", e.getMessage() + ". Torna-ho a provar més tard.");
            }
        }
        return "ex14/temps";
    }
}
