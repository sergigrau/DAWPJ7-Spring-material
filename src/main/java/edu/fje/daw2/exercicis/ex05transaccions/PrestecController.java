package edu.fje.daw2.exercicis.ex05transaccions;

import edu.fje.daw2.exercicis.ex04jpa.LlibreRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex05/prestecs")
public class PrestecController {

    private final PrestecService servei;
    private final PrestecRepository prestecs;
    private final LlibreRepository llibres;

    public PrestecController(PrestecService servei, PrestecRepository prestecs, LlibreRepository llibres) {
        this.servei = servei;
        this.prestecs = prestecs;
        this.llibres = llibres;
    }

    @GetMapping
    public String llistar(Model model) {
        model.addAttribute("llibres", llibres.findAll(Sort.by("titol")));
        model.addAttribute("prestecs", prestecs.findAllByOrderByIdDesc());
        return "ex05/prestecs";
    }

    @PostMapping
    public String prestar(@RequestParam long llibreId,
                          @RequestParam @NotBlank String soci,
                          RedirectAttributes redireccio) {
        try {
            servei.prestar(llibreId, soci);
            redireccio.addFlashAttribute("missatge", "Préstec registrat");
        } catch (IllegalStateException e) {
            redireccio.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ex05/prestecs";
    }
}
