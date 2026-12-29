package edu.fje.daw2.exercicis;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Bloc1MvcTests extends BaseTest {

    @Test
    void ex01MostraElNomILaTaula() throws Exception {
        mvc.perform(get("/ex01/hola").param("nom", "Anna"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Anna")));
        mvc.perform(get("/ex01/taula/7")).andExpect(content().string(containsString("70")));
    }

    @Test
    void ex02ValidaIRedirigeix() throws Exception {
        mvc.perform(post("/ex02/alumnes").with(csrf()).param("nom", "").param("correu", "x").param("nota", "11"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("El nom és obligatori")))
                .andExpect(content().string(containsString("El correu no és vàlid")))
                .andExpect(content().string(containsString("La nota màxima és 10")));
        mvc.perform(post("/ex02/alumnes").with(csrf())
                        .param("nom", "Berta").param("correu", "berta@example.com").param("nota", "9"))
                .andExpect(redirectedUrl("/ex02/alumnes"));
        mvc.perform(get("/ex02/alumnes")).andExpect(content().string(containsString("Berta")));
    }

    @Test
    void ex03CicleDeVidaDUnaTasca() throws Exception {
        String url = mvc.perform(post("/api/ex03/tasques").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titol\":\"Estudiar\",\"feta\":false}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getHeader("Location");
        mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titol\":\"Estudiar\",\"feta\":true}"))
                .andExpect(jsonPath("$.feta").value(true));
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("No existeix la tasca")));
        mvc.perform(post("/api/ex03/tasques").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titol\":\"\",\"feta\":false}"))
                .andExpect(status().isBadRequest());
    }
}
