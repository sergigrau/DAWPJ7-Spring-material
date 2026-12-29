package edu.fje.daw2.exercicis.ex14api;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Només els camps del JSON que ens interessen; la resta s'ignoren.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
record RespostaTemps(Actual current) {

    /**
     * @version 3.0 - 29/12/2026
     * @author sergi.grau@fje.edu
     */
    record Actual(@JsonProperty("temperature_2m") double temperatura,
                  @JsonProperty("wind_speed_10m") double vent) {
    }
}
