package edu.fje.daw2.exercicis;

import edu.fje.daw2.exercicis.ex10crud.Curs;
import edu.fje.daw2.exercicis.ex10crud.CursService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Ex10CrudTests extends BaseTest {

    @Autowired
    CursService servei;
    @Autowired
    EntityManager em;

    @Test
    void cicleComplet() throws Exception {
        long abans = alumnes();
        String url = mvc.perform(post("/ex10/cursos").with(csrf()).param("nom", "ASIX1"))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        long id = Long.parseLong(url.substring(url.lastIndexOf('/') + 1));

        for (String nom : new String[]{"Nil", "Ona"}) {
            mvc.perform(post(url + "/alumnes").with(csrf()).param("nom", nom).param("nota", "6"))
                    .andExpect(redirectedUrl(url));
        }
        assertEquals(abans + 2, alumnes());

        Curs curs = servei.un(id);
        String nil = url + "/alumnes/" + curs.getAlumnes().get(0).getId();
        mvc.perform(get(nil)).andExpect(status().isOk()).andExpect(content().string(containsString("Nil")));
        mvc.perform(post(nil).with(csrf()).param("nom", "Nil Roca").param("nota", "8")).andExpect(redirectedUrl(url));
        mvc.perform(post(url).with(csrf()).param("nom", "ASIX2")).andExpect(redirectedUrl(url));
        mvc.perform(get(url))
                .andExpect(content().string(containsString("Nil Roca")))
                .andExpect(content().string(containsString("ASIX2")));

        // orphanRemoval: en treure'l de la llista, desapareix de la taula
        mvc.perform(post(nil + "/esborrar").with(csrf())).andExpect(redirectedUrl(url));
        assertEquals(abans + 1, alumnes());

        // cascade: esborrar el curs esborra l'alumna que quedava
        mvc.perform(post(url + "/esborrar").with(csrf())).andExpect(redirectedUrl("/ex10/cursos"));
        assertEquals(abans, alumnes());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void mostraElsErrorsDeValidacio() throws Exception {
        long id = servei.tots().get(0).getId();
        mvc.perform(post("/ex10/cursos").with(csrf()).param("nom", " "))
                .andExpect(content().string(containsString("El nom del curs és obligatori")));
        mvc.perform(post("/ex10/cursos/" + id).with(csrf()).param("nom", ""))
                .andExpect(content().string(containsString("El nom del curs és obligatori")));
        mvc.perform(post("/ex10/cursos/" + id + "/alumnes").with(csrf()).param("nom", "Nil").param("nota", "11"))
                .andExpect(content().string(containsString("La nota màxima és 10")));
    }

    private long alumnes() {
        return em.createQuery("select count(a) from Alumne a", Long.class).getSingleResult();
    }
}
