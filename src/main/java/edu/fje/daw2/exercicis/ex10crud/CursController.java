package edu.fje.daw2.exercicis.ex10crud;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex10/cursos")
public class CursController {

    private final CursService servei;

    public CursController(CursService servei) {
        this.servei = servei;
    }

    // --- Cursos ---

    @GetMapping
    public String llistar(@ModelAttribute CursForm cursForm, Model model) {
        model.addAttribute("cursos", servei.tots());
        return "ex10/cursos";
    }

    @PostMapping
    public String crear(@Valid @ModelAttribute CursForm cursForm, BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            return llistar(cursForm, model);
        }
        return "redirect:/ex10/cursos/" + servei.crear(cursForm.getNom()).getId();
    }

    @GetMapping("/{id}")
    public String detall(@PathVariable long id, Model model) {
        Curs curs = servei.un(id);
        CursForm cursForm = new CursForm();
        cursForm.setNom(curs.getNom());
        model.addAttribute("curs", curs);
        model.addAttribute("cursForm", cursForm);
        model.addAttribute("matriculaForm", new MatriculaForm());
        return "ex10/curs";
    }

    @PostMapping("/{id}")
    public String reanomenar(@PathVariable long id, @Valid @ModelAttribute CursForm cursForm,
                             BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            model.addAttribute("curs", servei.un(id));
            model.addAttribute("matriculaForm", new MatriculaForm());
            return "ex10/curs";
        }
        servei.reanomenar(id, cursForm.getNom());
        return "redirect:/ex10/cursos/" + id;
    }

    // Un formulari HTML només pot fer GET i POST: per esborrar es fa servir una URL pròpia
    @PostMapping("/{id}/esborrar")
    public String esborrar(@PathVariable long id) {
        servei.esborrar(id);
        return "redirect:/ex10/cursos";
    }

    // --- Alumnes d'un curs ---

    @PostMapping("/{id}/alumnes")
    public String matricular(@PathVariable long id, @Valid @ModelAttribute MatriculaForm matriculaForm,
                             BindingResult errors, Model model) {
        if (errors.hasErrors()) {
            Curs curs = servei.un(id);
            CursForm cursForm = new CursForm();
            cursForm.setNom(curs.getNom());
            model.addAttribute("curs", curs);
            model.addAttribute("cursForm", cursForm);
            return "ex10/curs";
        }
        servei.matricular(id, matriculaForm.getNom(), matriculaForm.getNota());
        return "redirect:/ex10/cursos/" + id;
    }

    @GetMapping("/{id}/alumnes/{alumneId}")
    public String editarAlumne(@PathVariable long id, @PathVariable long alumneId, Model model) {
        Alumne alumne = servei.alumne(id, alumneId);
        MatriculaForm matriculaForm = new MatriculaForm();
        matriculaForm.setNom(alumne.getNom());
        matriculaForm.setNota(alumne.getNota());
        model.addAttribute("matriculaForm", matriculaForm);
        return "ex10/alumne";
    }

    // Les variables de la URL (id i alumneId) també són visibles a la plantilla
    @PostMapping("/{id}/alumnes/{alumneId}")
    public String modificarAlumne(@PathVariable long id, @PathVariable long alumneId,
                                  @Valid @ModelAttribute MatriculaForm matriculaForm, BindingResult errors) {
        if (errors.hasErrors()) {
            return "ex10/alumne";
        }
        servei.modificarAlumne(id, alumneId, matriculaForm.getNom(), matriculaForm.getNota());
        return "redirect:/ex10/cursos/" + id;
    }

    @PostMapping("/{id}/alumnes/{alumneId}/esborrar")
    public String esborrarAlumne(@PathVariable long id, @PathVariable long alumneId) {
        servei.esborrarAlumne(id, alumneId);
        return "redirect:/ex10/cursos/" + id;
    }
}
