package edu.fje.daw2.exercicis;

import com.jayway.jsonpath.JsonPath;
import edu.fje.daw2.exercicis.ex08metodes.Nota;
import edu.fje.daw2.exercicis.ex08metodes.NotaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Bloc3SecurityTests extends BaseTest {

    private static final String CONTRASENYA = "contrasenya-de-prova"; // application-test.properties

    @Autowired
    NotaService notes;

    @Test
    void ex07LoginIRols() throws Exception {
        mvc.perform(get("/ex07/privat")).andExpect(redirectedUrl("/ex07/login"));
        mvc.perform(get("/ex07/login")).andExpect(status().isOk());
        mvc.perform(formLogin("/ex07/login").user("anna").password(CONTRASENYA)).andExpect(authenticated());
        mvc.perform(formLogin("/ex07/login").user("anna").password("dolenta")).andExpect(unauthenticated());
        mvc.perform(get("/ex07/privat").with(user("anna").roles("USER"))).andExpect(status().isOk());
        mvc.perform(get("/ex07/admin").with(user("anna").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/ex07/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("joan")));
    }

    @Test
    void ex07SenseTokenCsrfEsRebutja() throws Exception {
        mvc.perform(post("/ex02/alumnes").param("nom", "X")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "anna")
    void ex08NomesElPropietariOLAdministrador() throws Exception {
        Nota nota = notes.afegir("anna", "Comprar pa");
        assertThrows(AccessDeniedException.class, () -> notes.de("joan"));
        assertThrows(AccessDeniedException.class, () -> notes.totes());

        String url = "/ex08/notes/" + nota.id() + "/esborrar";
        mvc.perform(get("/ex08/notes")).andExpect(content().string(containsString("Comprar pa")));
        mvc.perform(post(url).with(csrf()).with(user("joan").roles("USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/ex08/notes/totes").with(user("admin").roles("ADMIN")))
                .andExpect(content().string(containsString("Comprar pa")));
        mvc.perform(post(url).with(csrf())).andExpect(status().is3xxRedirection());
    }

    @Test
    void ex09TokenJwt() throws Exception {
        mvc.perform(get("/api/ex09/perfil")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/ex09/token").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuari\":\"anna\",\"contrasenya\":\"dolenta\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/ex09/perfil").header("Authorization", "Bearer " + token("anna")))
                .andExpect(jsonPath("$.usuari").value("anna"))
                .andExpect(jsonPath("$.rols[0]").value("USER"));
        mvc.perform(get("/api/ex09/admin").header("Authorization", "Bearer " + token("anna")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/ex09/admin").header("Authorization", "Bearer " + token("admin")))
                .andExpect(status().isOk());
    }

    private String token(String usuari) throws Exception {
        String json = mvc.perform(post("/api/ex09/token").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usuari\":\"" + usuari + "\",\"contrasenya\":\"" + CONTRASENYA + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }
}
