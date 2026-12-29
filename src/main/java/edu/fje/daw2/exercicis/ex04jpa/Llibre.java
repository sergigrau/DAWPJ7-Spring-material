package edu.fje.daw2.exercicis.ex04jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Entity
public class Llibre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titol;

    private int anyPublicacio;

    private int exemplars;

    // Molts llibres poden tenir el mateix autor. LAZY: només es carrega si cal.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Autor autor;

    // Bloqueig optimista: detecta dues modificacions simultànies (exercici 5)
    @Version
    private long versio;

    protected Llibre() {
    }

    public Llibre(String titol, int anyPublicacio, int exemplars, Autor autor) {
        this.titol = titol;
        this.anyPublicacio = anyPublicacio;
        this.exemplars = exemplars;
        this.autor = autor;
    }

    /** Resta un exemplar. La regla de negoci viu a l'entitat. */
    public void prestar() {
        if (exemplars == 0) {
            throw new IllegalStateException("No queden exemplars de " + titol);
        }
        exemplars--;
    }

    public Long getId() {
        return id;
    }

    public String getTitol() {
        return titol;
    }

    public int getAnyPublicacio() {
        return anyPublicacio;
    }

    public int getExemplars() {
        return exemplars;
    }

    public Autor getAutor() {
        return autor;
    }
}
