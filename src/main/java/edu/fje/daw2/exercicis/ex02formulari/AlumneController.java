package edu.fje.daw2.exercicis.ex02formulari;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Exercici 2: formulari amb validació i patró Post/Redirect/Get.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex02/alumnes")
public class AlumneController {

    private final AlumneService servei;

    // Injecció per constructor: Spring passa el servei automàticament
    public AlumneController(AlumneService servei) {
        this.servei = servei;
    }

    @GetMapping
    public String llistar(Model model) {
        model.addAttribute("alumneForm", new AlumneForm());
        model.addAttribute("alumnes", servei.tots());
        return "ex02/alumnes";
    }

    @PostMapping
    public String afegir(@Valid @ModelAttribute AlumneForm alumneForm,
                         BindingResult errors, // ha d'anar just després de l'objecte validat
                         Model model,
                         RedirectAttributes redireccio) {
        if (errors.hasErrors()) {
            model.addAttribute("alumnes", servei.tots());
            return "ex02/alumnes"; // torna a mostrar el formulari amb els errors
        }
        servei.afegir(alumneForm);
        redireccio.addFlashAttribute("missatge", "Alumne afegit: " + alumneForm.getNom());
        return "redirect:/ex02/alumnes"; // evita reenviar el formulari en recarregar
    }
}
