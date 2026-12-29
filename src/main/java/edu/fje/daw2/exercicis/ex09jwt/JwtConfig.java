package edu.fje.daw2.exercicis.ex09jwt;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Exercici 9: una segona cadena de filtres, sense sessió, per a l'API amb JWT.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Configuration
public class JwtConfig {

    @Bean
    @Order(1)
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/api/ex09/**") // només s'aplica a aquestes URL
                .authorizeHttpRequests(regles -> regles
                        .requestMatchers(HttpMethod.POST, "/api/ex09/token").permitAll()
                        .requestMatchers("/api/ex09/admin").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .sessionManagement(sessio -> sessio.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sense galetes no hi ha atac CSRF possible: el token viatja en una capçalera
                .csrf(csrf -> csrf.disable())
                .oauth2ResourceServer(servidor -> servidor
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorDeRols())))
                .build();
    }

    // Llegeix els rols de la reclamació "rols" i hi afegeix el prefix ROLE_
    private JwtAuthenticationConverter conversorDeRols() {
        JwtGrantedAuthoritiesConverter rols = new JwtGrantedAuthoritiesConverter();
        rols.setAuthoritiesClaimName("rols");
        rols.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(rols);
        return conversor;
    }

    @Bean
    SecretKey clauJwt(@Value("${app.jwt.secret}") String secret) {
        byte[] bytes;
        if (secret.isBlank()) {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
        } else {
            bytes = secret.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < 32) {
                throw new IllegalStateException("JWT_SECRET ha de tenir com a mínim 32 caràcters");
            }
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey clauJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clauJwt));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey clauJwt) {
        return NimbusJwtDecoder.withSecretKey(clauJwt).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // Comprova usuari i contrasenya amb els mateixos usuaris de l'exercici 7
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuracio) throws Exception {
        return configuracio.getAuthenticationManager();
    }
}
