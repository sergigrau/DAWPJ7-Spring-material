package edu.fje.daw2.exercicis.ex15tests;

import edu.fje.daw2.exercicis.ex03rest.Tasca;
import edu.fje.daw2.exercicis.ex03rest.TascaController;
import edu.fje.daw2.exercicis.ex03rest.TascaNoTrobadaException;
import edu.fje.daw2.exercicis.ex03rest.TascaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Nivell 4: només arrenca un controlador i simula el servei.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@WebMvcTest(TascaController.class)
@AutoConfigureMockMvc(addFilters = false) // sense els filtres de Spring Security
class Nivell4ControladorTests {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    TascaService servei;

    @Test
    void retornaLesTasquesEnJson() throws Exception {
        when(servei.totes()).thenReturn(List.of(new Tasca(1, "Estudiar", false)));
        mvc.perform(get("/api/ex03/tasques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titol").value("Estudiar"));
    }

    @Test
    void converteixLExcepcioEnUn404() throws Exception {
        when(servei.una(7)).thenThrow(new TascaNoTrobadaException(7));
        mvc.perform(get("/api/ex03/tasques/7")).andExpect(status().isNotFound());
    }
}
