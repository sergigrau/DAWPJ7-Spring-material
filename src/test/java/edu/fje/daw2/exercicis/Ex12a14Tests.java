package edu.fje.daw2.exercicis;

import edu.fje.daw2.exercicis.ex14api.Ciutat;
import edu.fje.daw2.exercicis.ex14api.Temps;
import edu.fje.daw2.exercicis.ex14api.TempsNoDisponibleException;
import edu.fje.daw2.exercicis.ex14api.TempsService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class Ex12a14Tests extends BaseTest {

    @MockitoBean
    TempsService temps;

    @Test
    void ex12CadaSessioTeElSeuCarreto() throws Exception {
        MockHttpSession anna = new MockHttpSession();
        for (String producte : new String[]{"MOTXILLA", "RATOLI"}) {
            mvc.perform(post("/ex12/botiga/afegir").session(anna).with(csrf()).param("producte", producte))
                    .andExpect(status().is3xxRedirection());
        }
        mvc.perform(get("/ex12/botiga").session(anna))
                .andExpect(content().string(containsString("60.90 €")))
                .andExpect(content().string(containsString("54.81 €"))); // amb el 10 % de descompte
        mvc.perform(get("/ex12/botiga").session(new MockHttpSession()))
                .andExpect(content().string(containsString("El carretó és buit")));
        mvc.perform(post("/ex12/botiga/buidar").session(anna).with(csrf()));
        mvc.perform(get("/ex12/botiga").session(anna))
                .andExpect(content().string(containsString("El carretó és buit")));
        mvc.perform(post("/ex12/botiga/afegir").with(csrf()).param("producte", "INVENTAT"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ex12RecordaElTemaEnUnaGaleta() throws Exception {
        var galeta = mvc.perform(post("/ex12/botiga/tema").with(csrf()).param("fosc", "true"))
                .andExpect(cookie().value("tema", "fosc"))
                .andExpect(cookie().httpOnly("tema", true))
                .andReturn().getResponse().getCookie("tema");
        mvc.perform(get("/ex12/botiga").cookie(galeta)).andExpect(content().string(containsString("Tema clar")));
        mvc.perform(get("/ex12/botiga")).andExpect(content().string(containsString("Tema fosc")));
    }

    @Test
    void ex13PujaDescarregaIEsborra() throws Exception {
        byte[] pdf = "%PDF-1.7 prova".getBytes(StandardCharsets.UTF_8);
        mvc.perform(multipart("/ex13/fitxers")
                        .file(new MockMultipartFile("fitxer", "../../apunts.pdf", "application/pdf", pdf)).with(csrf()))
                .andExpect(flash().attribute("missatge", "Fitxer desat: apunts.pdf"));

        String pagina = mvc.perform(get("/ex13/fitxers")).andReturn().getResponse().getContentAsString();
        String url = pagina.replaceAll("(?s).*href=\"(/ex13/fitxers/[0-9a-f-]{36})\".*", "$1");
        byte[] baixat = mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("attachment")))
                .andReturn().getResponse().getContentAsByteArray();
        assertEquals(new String(pdf, StandardCharsets.UTF_8), new String(baixat, StandardCharsets.UTF_8));

        mvc.perform(post(url + "/esborrar").with(csrf())).andExpect(status().is3xxRedirection());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void ex13RebutjaFitxersNoValids() throws Exception {
        // Diu que és un PDF, però el contingut és HTML
        mvc.perform(multipart("/ex13/fitxers").file(new MockMultipartFile("fitxer", "fals.pdf", "application/pdf",
                        "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8))).with(csrf()))
                .andExpect(flash().attribute("error", containsString("Només s'accepten")));
        mvc.perform(multipart("/ex13/fitxers").file(new MockMultipartFile("fitxer", "gran.pdf", "application/pdf",
                        new byte[2 * 1024 * 1024 + 1])).with(csrf()))
                .andExpect(flash().attribute("error", containsString("2 MB")));
        mvc.perform(get("/ex13/fitxers")).andExpect(content().string(not(containsString("fals.pdf"))));
    }

    @Test
    void ex14MostraElTempsOUnAvis() throws Exception {
        when(temps.actual(Ciutat.GIRONA)).thenReturn(new Temps("Girona", 12.5, 8));
        when(temps.actual(Ciutat.LLEIDA)).thenThrow(new TempsNoDisponibleException(null));
        mvc.perform(get("/ex14/temps").param("ciutat", "GIRONA"))
                .andExpect(content().string(containsString("Girona: 12.5 °C")));
        mvc.perform(get("/ex14/temps").param("ciutat", "LLEIDA"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string(containsString("no està disponible")));
    }
}
