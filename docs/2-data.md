# Bloc 2. Spring Data

## Exercici 4. JPA amb MySQL

**Objectiu:** treballar amb una base de dades relacional sense escriure el codi d'accés.

- `@Entity` converteix una classe en una taula.
- En estendre `JpaRepository`, Spring crea la implementació amb `save`, `findAll`, etc.
- `findByTitolContainingIgnoreCase` és una **consulta derivada**: Spring la dedueix del nom.
- `@Query` permet escriure JPQL, i `Pageable` pagina i ordena.
- `@EntityGraph` carrega els autors en la mateixa consulta i evita fer-ne una per llibre (problema **N+1**).

`ddl-auto=update` crea les taules automàticament. És còmode per aprendre, però en producció es fan servir migracions (Flyway o Liquibase).

**Prova-ho:** `/ex04/llibres` i `/api/ex04/estadistiques`. Per veure la taula des de MySQL:

```bash
docker compose exec mysql sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" -e "select * from llibre"'
```

**Reptes**
1. Cerca els llibres publicats entre dos anys amb una consulta derivada.
2. Crea un formulari per afegir llibres, amb un desplegable d'autors.
3. Activa `spring.jpa.show-sql=true`, treu l'`@EntityGraph` i explica què passa.

## Exercici 5. Relacions i transaccions

**Objectiu:** fer diverses operacions com una de sola: totes o cap.

- `Prestec` té una relació `@ManyToOne` amb `Llibre`.
- `PrestecService.prestar` desa el préstec i després resta un exemplar. Si no en queden, `@Transactional` desfà també el préstec.
- `@Version` detecta si dues persones modifiquen el mateix llibre alhora.

**Prova-ho:** presta *Solitud*, que no té exemplars, i comprova que no apareix a la llista.

**Reptes**
1. Treu `@Transactional` i repeteix la prova. Què queda a la base de dades? Torna'l a posar.
2. Afegeix la devolució d'un préstec, que sumi un exemplar.
3. Limita a tres els préstecs actius per soci i escriu-ne el test.

## Exercici 6. Documents amb MongoDB

**Objectiu:** comparar el model de documents amb el relacional.

- `@Document` associa la classe a una col·lecció. Les etiquetes són una llista dins del document, sense cap taula més.
- `MongoRepository` fa servir les mateixes consultes derivades que JPA.
- `@Aggregation` calcula la mitjana per llibre, com un `GROUP BY`.

**Prova-ho:** `/api/ex06/ressenyes?minim=4`, `/api/ex06/ressenyes?etiqueta=modernisme` i `/api/ex06/ressenyes/mitjanes`.

**Reptes**
1. Afegeix a cada ressenya una llista de respostes, cada una amb autor i text.
2. Crea una agregació que compti les ressenyes per etiqueta (`$unwind`).
3. Raona: per què els préstecs són a MySQL i les ressenyes a MongoDB?

## Exercici 10. CRUD i relació `@OneToMany`

Fes-lo després de l'exercici 5.

**Objectiu:** gestionar dues entitats relacionades: crear, llegir, modificar i esborrar.

- `Curs` té una llista `@OneToMany` i `Alumne` té el `@ManyToOne`. La clau forana (`curs_id`) és a la taula `alumne`.
- `cascade = ALL` desa i esborra els alumnes juntament amb el curs.
- `orphanRemoval = true` esborra un alumne quan es treu de la llista del curs.
- `Curs.afegir` i `Curs.treure` mantenen sincronitzats els dos costats de la relació.
- Dins d'una transacció, modificar l'entitat és suficient: JPA desa els canvis sense cridar `save()`.

**Prova-ho:** a `/ex10/cursos`, crea un curs, matricula-hi dos alumnes, modifica'n un i esborra el curs.

**Reptes**
1. Permet canviar un alumne de curs. Vigila: què fa `orphanRemoval` si el treus de la llista?
2. Mostra la nota mitjana de cada curs amb una consulta `@Query`.
3. Impedeix esborrar un curs que tingui alumnes i mostra'n el motiu.
