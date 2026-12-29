package edu.fje.daw2.exercicis;

import edu.fje.daw2.exercicis.ex06mongo.RessenyaRepository;
import edu.fje.daw2.exercicis.ex11google.UsuariGoogleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Arrenca l'aplicació sencera amb H2 i amb els repositoris de MongoDB simulats.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class BaseTest {

    @Autowired
    protected MockMvc mvc;

    @MockitoBean
    protected RessenyaRepository ressenyes;

    @MockitoBean
    protected UsuariGoogleRepository usuarisGoogle;
}
