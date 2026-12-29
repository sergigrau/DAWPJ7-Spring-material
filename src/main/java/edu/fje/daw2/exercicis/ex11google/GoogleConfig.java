package edu.fje.daw2.exercicis.ex11google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Exercici 11: login amb Google (OAuth2 i OpenID Connect).
 * Només s'activa si hi ha GOOGLE_CLIENT_ID: la resta d'exercicis funcionen sense credencials.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Configuration
@ConditionalOnExpression("!'${app.google.client-id}'.isEmpty()")
public class GoogleConfig {

    @Bean
    ClientRegistrationRepository proveidors(@Value("${app.google.client-id}") String id,
                                            @Value("${app.google.client-secret}") String secret) {
        return new InMemoryClientRegistrationRepository(CommonOAuth2Provider.GOOGLE.getBuilder("google")
                .clientId(id)
                .clientSecret(secret)
                .scope("openid", "profile", "email")
                .build());
    }

    @Bean
    @Order(0)
    SecurityFilterChain google(HttpSecurity http, UsuarisGoogleService usuaris) throws Exception {
        return http
                // Les dues últimes són les URL que Spring reserva per anar a Google i tornar-ne
                .securityMatcher("/ex11/**", "/oauth2/authorization/**", "/login/oauth2/code/**")
                .authorizeHttpRequests(regles -> regles
                        .requestMatchers("/ex11").permitAll()
                        // OIDC_USER: només qui ha entrat amb Google, no els usuaris de l'exercici 7
                        .anyRequest().hasAuthority("OIDC_USER"))
                .oauth2Login(login -> login
                        .loginPage("/ex11")
                        .defaultSuccessUrl("/ex11/perfil", true)
                        .failureUrl("/ex11?error")
                        .userInfoEndpoint(info -> info.oidcUserService(usuaris)))
                .build();
    }
}
