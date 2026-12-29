package edu.fje.daw2.exercicis.ex04jpa;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public interface LlibreRepository extends JpaRepository<Llibre, Long> {

    // Consulta derivada: Spring la dedueix del nom del mètode.
    // @EntityGraph carrega l'autor en la mateixa consulta i evita el problema N+1.
    @EntityGraph(attributePaths = "autor")
    Page<Llibre> findByTitolContainingIgnoreCase(String titol, Pageable pagina);

    // Consulta JPQL: treballa amb entitats, no amb taules
    @Query("""
            select new edu.fje.daw2.exercicis.ex04jpa.EstadisticaAutor(a.nom, count(l))
            from Llibre l join l.autor a
            group by a.id, a.nom
            order by count(l) desc, a.nom
            """)
    List<EstadisticaAutor> comptarPerAutor();
}
