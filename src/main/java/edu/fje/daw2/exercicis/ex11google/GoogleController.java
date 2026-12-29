package edu.fje.daw2.exercicis.ex11google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Controller
@RequestMapping("/ex11")
public class GoogleController {

    private final boolean configurat;
    private final String domini;

    public GoogleController(@Value("${app.google.client-id}") String clientId,
                            @Value("${app.google.domini}") String domini) {
        this.configurat = !clientId.isEmpty();
        this.domini = domini;
    }

    @GetMapping
    public String inici(Model model) {
        model.addAttribute("configurat", configurat);
        model.addAttribute("domini", domini);
        return "ex11/inici";
    }

    @GetMapping("/perfil")
    public String perfil(@AuthenticationPrincipal OidcUser usuari, Model model) {
        model.addAttribute("nom", usuari.getFullName());
        model.addAttribute("correu", usuari.getEmail());
        return "ex11/perfil";
    }
}
