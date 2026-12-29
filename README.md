# Exercicis de Spring

Quinze exercicis progressius amb Spring Boot 4.2.1 i Java 25. Cada un té un exemple resolt i reptes per ampliar-lo.

| Bloc | Exercici | Paquet |
|---|---|---|
| [1. Spring MVC](docs/1-mvc.md) | 1. Controladors i vistes | `ex01hola` |
| | 2. Formularis i validació | `ex02formulari` |
| | 3. API REST | `ex03rest` |
| | 12. Sessions i galetes | `ex12sessio` |
| | 13. Pujar i descarregar fitxers (després del 4) | `ex13fitxers` |
| | 14. Consumir una API externa | `ex14api` |
| [2. Spring Data](docs/2-data.md) | 4. JPA amb MySQL | `ex04jpa` |
| | 5. Relacions i transaccions | `ex05transaccions` |
| | 6. Documents amb MongoDB | `ex06mongo` |
| | 10. CRUD i `@OneToMany` (després del 5) | `ex10crud` |
| [3. Spring Security](docs/3-security.md) | 7. Login i rols | `ex07login` |
| | 8. Seguretat als mètodes | `ex08metodes` |
| | 9. API amb JWT | `ex09jwt` |
| | 11. Login amb Google (opcional) | `ex11google` |
| [4. Tests](docs/4-tests.md) | 15. Quatre nivells de tests | `ex15tests` (a `src/test`) |

## Contenidors

| Servei | Imatge | Des del Mac | Dins de Docker |
|---|---|---|---|
| `app` | la del `Dockerfile` | `localhost:8080` | `app:8080` |
| `mysql` | `mysql:8.4` | `localhost:3307` | `mysql:3306` |
| `mongodb` | `mongo:8.0` | `localhost:27018` | `mongodb:27017` |

Els ports de les bases de dades no són els habituals per no xocar amb altres contenidors.
Només s'hi pot accedir des del mateix ordinador.
Les dades i els fitxers pujats es desen en volums i sobreviuen als contenidors.

## Posar-ho en marxa

La primera vegada en un altre ordinador, copia `.env.example` a `.env` i canvia'n les contrasenyes.

```bash
docker compose up -d --build --wait
```

Obre <http://localhost:8080>. Per provar tots els exercicis de cop:

```bash
./comprova.sh
```

| Què vols fer | Ordre |
|---|---|
| Aplicar canvis del codi | `docker compose up -d --build --wait` |
| Veure els registres | `docker compose logs -f app` |
| Aturar i conservar les dades | `docker compose down` |
| Aturar i **esborrar totes les dades** | `docker compose down -v` |

MySQL i MongoDB només llegeixen les contrasenyes de `.env` quan es creen els volums.
Si les canvies després, cal esborrar les dades amb `down -v`.

## Desenvolupar amb IntelliJ

Per no reconstruir la imatge a cada canvi, deixa les bases de dades a Docker i executa l'aplicació des de l'IDE:

1. `docker compose stop app`, per alliberar el port 8080.
2. Obre la carpeta del projecte i tria el SDK 25.
3. Executa `SpringExercicisApplication`. Llegeix la configuració de `.env`.

El directori de treball de l'execució ha de ser l'arrel del projecte, que és el valor per defecte.

## Tests

`./mvnw test` no necessita Docker: H2 substitueix MySQL i els repositoris de MongoDB se simulen.
Les consultes reals a MySQL i MongoDB les prova `comprova.sh`.
