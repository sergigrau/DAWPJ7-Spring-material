package edu.fje.daw2.exercicis;

import edu.fje.daw2.exercicis.ex04jpa.Llibre;
import edu.fje.daw2.exercicis.ex04jpa.LlibreRepository;
import edu.fje.daw2.exercicis.ex05transaccions.PrestecRepository;
import edu.fje.daw2.exercicis.ex05transaccions.PrestecService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Bloc2DataTests extends BaseTest {

    @Autowired
    LlibreRepository llibres;
    @Autowired
    PrestecRepository prestecs;
    @Autowired
    PrestecService servei;

    @Test
    void ex04CercaPaginaIAgrupa() throws Exception {
        mvc.perform(get("/ex04/llibres").param("titol", "SOLITUD"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Víctor Català")));
        mvc.perform(get("/ex04/llibres")).andExpect(content().string(containsString("5 llibres")));
        mvc.perform(get("/api/ex04/estadistiques"))
                .andExpect(jsonPath("$[0].autor").value("Mercè Rodoreda"))
                .andExpect(jsonPath("$[0].llibres").value(3));
    }

    @Test
    void ex05PrestaIRestaUnExemplar() {
        Llibre llibre = buscar("Aloma");
        long abans = prestecs.count();
        servei.prestar(llibre.getId(), "Anna");
        assertEquals(llibre.getExemplars() - 1, buscar("Aloma").getExemplars());
        assertEquals(abans + 1, prestecs.count());
    }

    @Test
    void ex05DesfaElPrestecSiNoHiHaExemplars() throws Exception {
        long id = buscar("Solitud").getId();
        long abans = prestecs.count();
        assertThrows(IllegalStateException.class, () -> servei.prestar(id, "Anna"));
        assertEquals(abans, prestecs.count());
        mvc.perform(post("/ex05/prestecs").with(csrf()).param("llibreId", "" + id).param("soci", "Anna"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/ex05/prestecs")).andExpect(status().isOk());
    }

    @Test
    void ex06CreaIValidaRessenyes() throws Exception {
        when(ressenyes.save(any())).thenAnswer(crida -> crida.getArgument(0));
        mvc.perform(post("/api/ex06/ressenyes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"llibre\":\"Aloma\",\"puntuacio\":4}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.llibre").value("Aloma"));
        mvc.perform(post("/api/ex06/ressenyes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"llibre\":\"Aloma\",\"puntuacio\":9}"))
                .andExpect(status().isBadRequest());
    }

    private Llibre buscar(String titol) {
        return llibres.findAll().stream().filter(l -> l.getTitol().equals(titol)).findFirst().orElseThrow();
    }
}
