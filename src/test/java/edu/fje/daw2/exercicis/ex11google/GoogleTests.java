package edu.fje.daw2.exercicis.ex11google;

import edu.fje.daw2.exercicis.ex06mongo.RessenyaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prova la configuració amb credencials fictícies, sense connectar-se a Google.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@SpringBootTest(properties = {
        "app.google.client-id=prova", "app.google.client-secret=prova", "app.google.domini=fje.edu",
        "spring.datasource.url=jdbc:h2:mem:google;MODE=MySQL;DB_CLOSE_DELAY=-1"})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GoogleTests {

    @Autowired
    MockMvc mvc;
    @Autowired
    UsuarisGoogleService servei;
    @MockitoBean
    UsuariGoogleRepository usuaris;
    @MockitoBean
    RessenyaRepository ressenyes;

    @Test
    void enviaAGoogleIProtegeixElPerfil() throws Exception {
        mvc.perform(get("/ex11")).andExpect(content().string(containsString("Entra amb Google")));
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(header().string("Location", startsWith("https://accounts.google.com/")));
        mvc.perform(get("/ex11/perfil")).andExpect(redirectedUrl("/ex11"));
        mvc.perform(get("/ex11/perfil").with(user("anna").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/ex11/perfil").with(oidcLogin()
                        .authorities(AuthorityUtils.createAuthorityList("OIDC_USER"))
                        .idToken(token -> token.claim("name", "Laia").claim("email", "laia@fje.edu"))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Laia")));
        // La resta d'exercicis segueixen fent servir el login propi
        mvc.perform(get("/ex07/privat")).andExpect(redirectedUrl("/ex07/login"));
    }

    @Test
    void nomesAcceptaElDominiAutoritzat() {
        servei.comprovarIDesar(usuari("fje.edu"));
        verify(usuaris).save(argThat(u -> u.id().equals("123") && u.correu().equals("laia@fje.edu")));
    }

    @Test
    void rebutjaAltresDominisIComptesPersonals() {
        assertThrows(OAuth2AuthenticationException.class, () -> servei.comprovarIDesar(usuari("altre.cat")));
        assertThrows(OAuth2AuthenticationException.class, () -> servei.comprovarIDesar(usuari(null)));
        verify(usuaris, never()).save(any());
    }

    private OidcUser usuari(String domini) {
        OidcIdToken.Builder token = OidcIdToken.withTokenValue("prova")
                .subject("123").claim("email", "laia@fje.edu").claim("name", "Laia");
        if (domini != null) {
            token.claim("hd", domini);
        }
        return new DefaultOidcUser(AuthorityUtils.createAuthorityList("OIDC_USER"), token.build());
    }
}
