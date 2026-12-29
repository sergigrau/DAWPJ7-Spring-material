package edu.fje.daw2.exercicis.ex06mongo;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

/**
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
public interface RessenyaRepository extends MongoRepository<Ressenya, String> {

    // El mateix estil de consultes derivades que amb JPA
    List<Ressenya> findByPuntuacioGreaterThanEqual(int minim);

    // Busca dins de la llista d'etiquetes de cada document
    List<Ressenya> findByEtiquetesContaining(String etiqueta);

    // Agregació: l'equivalent del GROUP BY
    @Aggregation(pipeline = {
            "{ $group: { _id: '$llibre', mitjana: { $avg: '$puntuacio' }, total: { $sum: 1 } } }",
            "{ $project: { _id: 0, llibre: '$_id', mitjana: 1, total: 1 } }",
            "{ $sort: { mitjana: -1, llibre: 1 } }"
    })
    List<MitjanaLlibre> mitjanesPerLlibre();
}
