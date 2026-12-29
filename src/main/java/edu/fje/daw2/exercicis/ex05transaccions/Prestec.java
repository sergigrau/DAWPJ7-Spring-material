package edu.fje.daw2.exercicis.ex05transaccions;

import edu.fje.daw2.exercicis.ex04jpa.Llibre;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Entity
public class Prestec {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Llibre llibre;

    @Column(nullable = false)
    private String soci;

    @Column(nullable = false)
    private LocalDate data;

    protected Prestec() {
    }

    public Prestec(Llibre llibre, String soci, LocalDate data) {
        this.llibre = llibre;
        this.soci = soci;
        this.data = data;
    }

    public Long getId() {
        return id;
    }

    public Llibre getLlibre() {
        return llibre;
    }

    public String getSoci() {
        return soci;
    }

    public LocalDate getData() {
        return data;
    }
}
