package edu.fje.daw2.exercicis.ex14api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Exercici 14: el nostre servidor fa de client d'una altra API.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class TempsService {

    private final RestClient client;

    // El constructor de RestClient ja porta els temps d'espera d'application.properties
    public TempsService(RestClient.Builder constructor, @Value("${app.temps.url}") String url) {
        this.client = constructor.baseUrl(url).build();
    }

    public Temps actual(Ciutat ciutat) {
        try {
            RespostaTemps resposta = client.get()
                    .uri(uri -> uri.path("/v1/forecast")
                            .queryParam("latitude", ciutat.getLatitud())
                            .queryParam("longitude", ciutat.getLongitud())
                            .queryParam("current", "temperature_2m,wind_speed_10m")
                            .build())
                    .retrieve() // un codi 4xx o 5xx llança una excepció
                    .body(RespostaTemps.class);
            if (resposta == null || resposta.current() == null) {
                throw new RestClientException("Resposta sense dades");
            }
            return new Temps(ciutat.getNom(), resposta.current().temperatura(), resposta.current().vent());
        } catch (RestClientException e) {
            throw new TempsNoDisponibleException(e);
        }
    }
}
