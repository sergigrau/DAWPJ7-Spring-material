# Bloc 1. Spring MVC

## Exercici 1. Controladors i vistes

**Objectiu:** entendre el camí d'una petició: URL → controlador → model → vista.

- `@Controller` marca la classe i `@GetMapping` associa un mètode a una URL.
- `@RequestParam` llegeix `?nom=Anna`. `@PathVariable` llegeix el `7` de `/taula/7`.
- El mètode retorna el nom de la plantilla de Thymeleaf, no l'HTML.

**Prova-ho:** `/ex01/hola?nom=Anna`, `/ex01/taula/7` i `/ex01/taula/abc`. Per què l'última dona un error 400?

**Reptes**
1. Afegeix `/ex01/suma?a=2&b=3`, que mostri el resultat.
2. Fes que la taula accepti un paràmetre `fins`, amb valor 10 per defecte.
3. Pinta de color diferent les files parelles amb `th:each` i `th:classappend`.

## Exercici 2. Formularis i validació

**Objectiu:** rebre dades, validar-les al servidor i mostrar els errors.

- `AlumneForm` conté les regles: `@NotBlank`, `@Email`, `@Min` i `@Max`.
- `@Valid` les comprova i `BindingResult` en recull els errors.
- Si tot va bé, es redirigeix (**Post/Redirect/Get**). Així, recarregar la pàgina no torna a enviar el formulari.
- El controlador rep `AlumneService` pel constructor: és la injecció de dependències.

**Prova-ho:** envia el formulari buit i després amb dades correctes. Recarrega la pàgina.

**Reptes**
1. Afegeix un camp `dataNaixement` que hagi de ser del passat (`@Past`).
2. Rebutja un correu repetit amb `errors.rejectValue(...)`.
3. Afegeix un botó per esborrar un alumne.

## Exercici 3. API REST

**Objectiu:** oferir dades en JSON amb els verbs i codis HTTP correctes.

| Operació | Petició | Resposta |
|---|---|---|
| Llistar | `GET /api/ex03/tasques` | 200 |
| Crear | `POST /api/ex03/tasques` | 201 i `Location` |
| Modificar | `PUT /api/ex03/tasques/{id}` | 200 o 404 |
| Esborrar | `DELETE /api/ex03/tasques/{id}` | 204 o 404 |

- `@RestController` converteix el resultat a JSON.
- `ErrorsTasques` centralitza els errors i els retorna com a `ProblemDetail`.

**Prova-ho:** fes servir `peticions.http`.

**Reptes**
1. Filtra per estat: `GET /api/ex03/tasques?feta=true`.
2. Afegeix `PATCH /{id}/feta` per marcar una tasca com a feta.
3. Escriu un test per a cada repte a `Bloc1MvcTests`.

## Exercici 12. Sessions i galetes

**Objectiu:** recordar dades entre peticions. HTTP no té memòria: cada petició arriba sola.

| | Sessió | Galeta |
|---|---|---|
| On es desen les dades | Al servidor | Al navegador |
| L'usuari les pot modificar | No | Sí |
| Aquí serveix per a | El carretó | El tema clar o fosc |

- `@SessionScope` crea un `Carreto` per sessió. El navegador només en guarda l'identificador, a la galeta `JSESSIONID`.
- `@CookieValue` llegeix una galeta i `ResponseCookie` la crea, amb caducitat, `HttpOnly` i `SameSite`.
- No desis mai dades sensibles ni preus en una galeta: l'usuari les pot canviar.

**Prova-ho:** omple el carretó i obre `/ex12/botiga` en una finestra privada. Mira les galetes a les eines del navegador.

**Reptes**
1. Permet treure una sola unitat d'un producte.
2. Mostra quantes vegades ha visitat la botiga l'usuari, amb una galeta.
3. Reinicia l'aplicació: què passa amb el carretó? Investiga què aporta Spring Session.

## Exercici 13. Pujar i descarregar fitxers

Fes-lo després de l'exercici 4, perquè desa dades amb JPA.

**Objectiu:** rebre fitxers sense obrir forats de seguretat.

- El formulari necessita `enctype="multipart/form-data"` i el controlador rep un `MultipartFile`.
- El tipus es comprova pels **primers bytes**. L'extensió i el `Content-Type` es poden falsificar.
- Al disc es desa amb un identificador (UUID), mai amb el nom que envia l'usuari.
- A MySQL hi ha la fitxa (nom, tipus i mida) i al disc, el contingut.
- A Docker, la carpeta és un **volum**: sense ell, els fitxers es perdrien en recrear el contenidor.

**Prova-ho:** puja un PDF. Canvia l'extensió d'un `.txt` a `.pdf` i prova de pujar-lo.

**Reptes**
1. Mostra les imatges a la pàgina, en lloc de només descarregar-les.
2. Associa cada fitxer a un alumne de l'exercici 10.
3. Fes que només l'administrador pugui esborrar fitxers.

## Exercici 14. Consumir una API externa

**Objectiu:** fer que el teu servidor sigui client d'un altre servei.

- `RestClient` fa la petició i converteix el JSON en un `record`.
- S'utilitza [Open-Meteo](https://open-meteo.com/), que no demana clau per a usos no comercials.
- Hi ha **temps d'espera** a `application.properties`. Sense ells, una API lenta deixaria la pàgina penjada.
- Si l'API falla, es mostra un avís i un codi 503. L'aplicació continua funcionant.
- `TempsServiceTests` simula l'API amb `MockRestServiceServer`: els tests no depenen d'internet.

**Prova-ho:** consulta una ciutat. Després canvia `app.temps.url` per una adreça inexistent i mira què passa.

**Reptes**
1. Afegeix la previsió de demà.
2. Guarda la resposta durant 10 minuts per no repetir peticions (`@Cacheable`).
3. Ofereix les mateixes dades en JSON a `/api/ex14/temps`.
