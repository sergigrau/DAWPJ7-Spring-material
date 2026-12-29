package edu.fje.daw2.exercicis.ex09jwt;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@RestController
@RequestMapping("/api/ex09")
public class JwtController {

    private static final Duration DURADA = Duration.ofMinutes(15);

    /**
     * @version 3.0 - 29/12/2026
     * @author sergi.grau@fje.edu
     */
    public record Credencials(@NotBlank String usuari, @NotBlank String contrasenya) {
    }

    /**
     * @version 3.0 - 29/12/2026
     * @author sergi.grau@fje.edu
     */
    public record Token(String token, long caducaEnSegons) {
    }

    private final AuthenticationManager autenticador;
    private final JwtEncoder codificador;

    public JwtController(AuthenticationManager autenticador, JwtEncoder codificador) {
        this.autenticador = autenticador;
        this.codificador = codificador;
    }

    @PostMapping("/token")
    public Token token(@Valid @RequestBody Credencials credencials) {
        Authentication usuari = autenticador.authenticate(UsernamePasswordAuthenticationToken
                .unauthenticated(credencials.usuari(), credencials.contrasenya()));

        List<String> rols = usuari.getAuthorities().stream()
                .map(autoritat -> autoritat.getAuthority())
                .filter(nom -> nom != null && nom.startsWith("ROLE_"))
                .map(nom -> nom.substring("ROLE_".length()))
                .toList();
        Instant ara = Instant.now();
        JwtClaimsSet reclamacions = JwtClaimsSet.builder()
                .subject(usuari.getName())
                .issuedAt(ara)
                .expiresAt(ara.plus(DURADA))
                .claim("rols", rols)
                .build();
        JwsHeader capcalera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = codificador.encode(JwtEncoderParameters.from(capcalera, reclamacions)).getTokenValue();
        return new Token(token, DURADA.toSeconds());
    }

    @GetMapping("/perfil")
    public Map<String, Object> perfil(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("usuari", jwt.getSubject(), "rols", jwt.getClaimAsStringList("rols"));
    }

    @GetMapping("/admin")
    public Map<String, String> admin() {
        return Map.of("missatge", "Només ho veuen els administradors");
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, String> credencialsIncorrectes() {
        return Map.of("error", "Usuari o contrasenya incorrectes");
    }
}
