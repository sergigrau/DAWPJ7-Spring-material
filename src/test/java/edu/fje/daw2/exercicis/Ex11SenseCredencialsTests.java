package edu.fje.daw2.exercicis;

import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Ex11SenseCredencialsTests extends BaseTest {

    @Test
    void laPaginaExplicaQueFaltaConfigurarGoogle() throws Exception {
        mvc.perform(get("/ex11"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Falten les credencials")));
        mvc.perform(get("/ex11/perfil")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/ex11/perfil").with(user("anna").roles("USER"))).andExpect(status().isForbidden());
    }
}
