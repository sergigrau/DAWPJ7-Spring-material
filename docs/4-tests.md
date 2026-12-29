# Bloc 4. Tests

## Exercici 15. Quatre nivells de tests

**Objectiu:** triar el test més senzill que serveixi per comprovar cada cosa.

El codi és a `src/test/java/edu/fje/daw2/exercicis/ex15tests`.

| Nivell | Eina | Què prova | Què arrenca |
|---|---|---|---|
| 1 | JUnit | Càlculs i regles (`CalculadoraPreus`) | Res |
| 2 | Mockito | Un servei amb els repositoris simulats | Res |
| 3 | `@DataJpaTest` | Les consultes a la base de dades | JPA amb H2 |
| 4 | `@WebMvcTest` | URL, codis HTTP i JSON | Un sol controlador |

Els tests `Bloc1MvcTests`, `Bloc2DataTests` i similars fan servir `@SpringBootTest`, que arrenca tota l'aplicació. Són els més complets i també els més lents: convé tenir-ne pocs.

- Tot test té tres parts: **preparar, executar i comprovar**.
- `@ParameterizedTest` repeteix el mateix test amb dades diferents. Prova sempre els **límits**.
- `when(...)` defineix què respon un objecte simulat. `verify(...)` comprova que s'ha cridat.
- Un test ha de poder fallar. Trenca el codi expressament i comprova que se n'adona.

**Prova-ho:** a IntelliJ, clic dret a la carpeta `ex15tests` i *Run*. O bé:

```bash
./mvnw test -Dtest='Nivell*'
```

**Reptes**
1. Canvia `>=` per `>` a `CalculadoraPreus`. Quin test falla?
2. Amb TDD, afegeix les despeses d'enviament: 4,95 euros, i gratuïtes a partir de 30. Escriu primer els tests.
3. Escriu els tests dels reptes que hagis fet als altres exercicis.
