package edu.fje.daw2.exercicis.ex14api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Simula l'API externa: el test no depèn d'internet.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
class TempsServiceTests {

    MockRestServiceServer api;
    TempsService servei;

    @BeforeEach
    void preparar() {
        RestClient.Builder constructor = RestClient.builder();
        api = MockRestServiceServer.bindTo(constructor).build();
        servei = new TempsService(constructor, "https://temps.example");
    }

    @Test
    void llegeixLaResposta() {
        api.expect(requestTo(startsWith("https://temps.example/v1/forecast")))
                .andExpect(queryParam("latitude", "41.98"))
                .andRespond(withSuccess("""
                        {"elevation": 29, "current": {"temperature_2m": 12.5, "wind_speed_10m": 8.4}}
                        """, MediaType.APPLICATION_JSON));
        assertEquals(new Temps("Girona", 12.5, 8.4), servei.actual(Ciutat.GIRONA));
        api.verify();
    }

    @Test
    void avisaSiLApiFallaONoEnviaDades() {
        api.expect(requestTo(startsWith("https://temps.example"))).andRespond(withServerError());
        assertThrows(TempsNoDisponibleException.class, () -> servei.actual(Ciutat.LLEIDA));
        api.reset();
        api.expect(requestTo(startsWith("https://temps.example")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        assertThrows(TempsNoDisponibleException.class, () -> servei.actual(Ciutat.LLEIDA));
    }
}
