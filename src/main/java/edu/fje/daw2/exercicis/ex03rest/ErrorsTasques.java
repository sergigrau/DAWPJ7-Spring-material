package edu.fje.daw2.exercicis.ex03rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converteix les excepcions en respostes JSON estàndard (RFC 9457, ProblemDetail).
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@RestControllerAdvice(assignableTypes = TascaController.class)
public class ErrorsTasques extends ResponseEntityExceptionHandler {

    @ExceptionHandler(TascaNoTrobadaException.class)
    public ProblemDetail noTrobada(TascaNoTrobadaException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
