package edu.fje.daw2.exercicis.ex07login;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Exercici 7: qui pot entrar a cada URL i com s'inicia la sessió.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Configuration
@EnableMethodSecurity // activa @PreAuthorize (exercici 8)
public class SeguretatWebConfig {

    @Bean
    @Order(2) // la cadena de l'exercici 9 té prioritat per a les seves URL
    SecurityFilterChain web(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(regles -> regles
                        // Blocs 1 i 2: públics
                        .requestMatchers("/", "/index.html", "/css/**", "/error", "/actuator/health").permitAll()
                        .requestMatchers("/ex01/**", "/ex02/**", "/ex04/**", "/ex05/**", "/ex10/**").permitAll()
                        .requestMatchers("/ex12/**", "/ex13/**", "/ex14/**").permitAll()
                        .requestMatchers("/api/ex03/**", "/api/ex04/**", "/api/ex06/**").permitAll()
                        // Bloc 3 (/ex11 explica com configurar Google si encara no ho està)
                        .requestMatchers("/ex11").permitAll()
                        .requestMatchers("/ex11/**").hasAuthority("OIDC_USER")
                        .requestMatchers("/ex07/admin").hasRole("ADMIN")
                        // Tot el que no s'ha dit abans exigeix haver iniciat la sessió
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/ex07/login")
                        .defaultSuccessUrl("/ex07/privat")
                        .permitAll())
                .logout(sortida -> sortida.logoutSuccessUrl("/"))
                // Aquestes API són públiques i no fan servir la sessió, per això no cal el token CSRF
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/ex03/**", "/api/ex06/**"))
                .build();
    }

    @Bean
    PasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }
}
