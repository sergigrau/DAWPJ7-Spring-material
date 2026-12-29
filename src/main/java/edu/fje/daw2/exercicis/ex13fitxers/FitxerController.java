package edu.fje.daw2.exercicis.ex13fitxers;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex13/fitxers")
public class FitxerController {

    private final FitxerService servei;

    public FitxerController(FitxerService servei) {
        this.servei = servei;
    }

    @GetMapping
    public String llistar(Model model) {
        model.addAttribute("fitxers", servei.tots());
        return "ex13/fitxers";
    }

    @PostMapping
    public String pujar(@RequestParam MultipartFile fitxer, RedirectAttributes redireccio) {
        try {
            redireccio.addFlashAttribute("missatge", "Fitxer desat: " + servei.desar(fitxer).getNom());
        } catch (FitxerNoValidException e) {
            redireccio.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ex13/fitxers";
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> descarregar(@PathVariable UUID id) {
        Fitxer fitxer = servei.un(id);
        // attachment: el navegador el descarrega en lloc d'obrir-lo dins de la nostra web
        ContentDisposition disposicio = ContentDisposition.attachment()
                .filename(fitxer.getNom(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fitxer.getTipus().getMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposicio.toString())
                .body(servei.contingut(fitxer));
    }

    @PostMapping("/{id}/esborrar")
    public String esborrar(@PathVariable UUID id) {
        servei.esborrar(id);
        return "redirect:/ex13/fitxers";
    }
}
