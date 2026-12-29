# Bloc 3. Spring Security

Usuaris: `anna` i `joan` (rol USER) i `admin` (rol ADMIN). La contrasenya és `DEMO_PASSWORD`, al fitxer `.env`.

## Exercici 7. Login i rols

**Objectiu:** distingir entre **autenticació** (qui ets) i **autorització** (què pots fer).

- `SeguretatWebConfig` diu quines URL són públiques. La resta exigeix iniciar la sessió.
- `UsuarisMySql` explica a Spring Security com buscar els usuaris a la base de dades.
- Només es desa el hash BCrypt de la contrasenya.
- Els formularis porten un token **CSRF**, que `th:action` afegeix automàticament.

**Prova-ho:** obre `/ex07/privat` sense sessió, entra com a `anna` i visita `/ex07/admin`. Repeteix-ho com a `admin`.

**Reptes**
1. Crea una pàgina de registre per a usuaris nous, sempre amb el rol USER.
2. Afegeix el rol `BIBLIOTECARI` i fes que només ell pugui registrar préstecs a l'exercici 5.
3. Canvia `th:action` per `action` al login. Quin error surt i per què?

## Exercici 8. Seguretat als mètodes

**Objectiu:** protegir la lògica de negoci, no només les URL.

- `@EnableMethodSecurity` activa `@PreAuthorize`.
- Les regles poden fer servir els paràmetres (`#propietari`) i cridar altres mètodes (`@notaService.esPropietari`).
- Amagar un botó amb `sec:authorize` no protegeix res: la regla ha de ser al servidor.

**Prova-ho:** crea una nota com a `anna`. Com a `joan`, visita `/ex08/notes/totes`.

**Reptes**
1. Permet modificar una nota només a qui l'ha escrita.
2. Desa les notes a MySQL en lloc de la memòria.
3. Crea l'anotació pròpia `@NomesAdmin` a partir de `@PreAuthorize`.

## Exercici 9. API amb JWT

**Objectiu:** protegir una API sense sessions ni galetes.

1. El client envia usuari i contrasenya a `POST /api/ex09/token`.
2. El servidor retorna un token signat que caduca al cap de 15 minuts.
3. El client l'envia a cada petició: `Authorization: Bearer <token>`.

- `JwtConfig` defineix una segona cadena de filtres, només per a `/api/ex09/**`.
- El token va **signat, no xifrat**: tothom qui el tingui en pot llegir el contingut. No hi posis dades sensibles.

**Prova-ho:** fes servir `peticions.http`. Un 401 vol dir que no saben qui ets. Un 403, que no tens permís.

**Reptes**
1. Protegeix l'API de tasques de l'exercici 3 amb JWT.
2. Redueix la caducitat a un minut i mira la resposta quan caduca. Pista: hi ha un marge de 60 segons.
3. Raona: com invalidaries un token abans que caduqui?

## Exercici 11. Login amb Google (opcional)

**Objectiu:** delegar l'autenticació en un proveïdor extern amb OAuth2 i OpenID Connect.

1. L'usuari prem *Entra amb Google* i l'aplicació l'envia a Google.
2. Google l'identifica i el retorna a l'aplicació amb un codi.
3. L'aplicació bescanvia el codi per les dades de l'usuari. Mai no en veu la contrasenya.
4. `UsuarisGoogleService` comprova el domini i desa l'usuari a MongoDB.

**Configuració**

1. A [Google Cloud Console](https://console.cloud.google.com/), crea un projecte i configura la pantalla de consentiment.
2. Crea unes credencials *ID de client d'OAuth* del tipus *Aplicació web*.
3. Afegeix-hi aquest URI de redirecció: `http://localhost:8080/login/oauth2/code/google`. Si canvies `APP_PORT`, canvia'l també aquí.
4. Omple `GOOGLE_CLIENT_ID` i `GOOGLE_CLIENT_SECRET` a `.env`. No els escriguis mai al codi.
5. Executa `docker compose up -d --wait`.

`GOOGLE_DOMAIN` limita l'accés a un domini de Google Workspace. Si és buit, hi pot entrar qualsevol compte de Google.

**Error habitual:** amb el permís `openid`, Spring fa servir un `OidcUserService`. Si el control del domini és en un `OAuth2UserService`, no s'executa mai i hi entra tothom.

**Prova-ho:** entra a `/ex11` amb un compte del domini i amb un de personal.

**Reptes**
1. Mostra la foto de l'usuari (`getPicture()`).
2. Afegeix GitHub com a segon proveïdor. Per què necessita un `OAuth2UserService`?
3. Assigna el rol ADMIN als correus d'una llista desada a MongoDB.
