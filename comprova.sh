#!/usr/bin/env bash
# Prova tots els exercicis contra els contenidors en marxa. No modifica les dades de MySQL ni de MongoDB.
cd "$(dirname "$0")" || exit 1
[ -f .env ] || { echo "Falta el fitxer .env"; exit 1; }
set -a; . ./.env; set +a
B="http://localhost:${APP_PORT:-8080}"
GALETES=$(mktemp) || exit 1
trap 'rm -f "$GALETES"' EXIT
errors=0

# prova "nom" "text o codi esperat" "resposta"
prova() {
  if grep -qF -- "$2" <<<"$3"; then echo "OK     $1"; else echo "ERROR  $1 (s'esperava: $2)"; errors=$((errors + 1)); fi
}
web()   { curl -s -m 10 -b "$GALETES" -c "$GALETES" "$@"; }
codi()  { curl -s -m 10 -o /dev/null -w '%{http_code}' "$@"; }
csrf()  { web "$B$1" | sed -n 's/.*name="_csrf"[^>]*value="\([^"]*\)".*/\1/p' | head -1; }
token() { curl -s -m 10 -H 'Content-Type: application/json' \
            -d "{\"usuari\":\"$1\",\"contrasenya\":\"$DEMO_PASSWORD\"}" "$B/api/ex09/token" \
          | sed -n 's/.*"token":"\([^"]*\)".*/\1/p'; }

prova "Ex. 1  salutació"               "Anna" "$(web "$B/ex01/hola?nom=Anna")"
prova "Ex. 2  validació"               "El nom és obligatori" \
  "$(web --data-urlencode "_csrf=$(csrf /ex02/alumnes)" -d nom= "$B/ex02/alumnes")"
prova "Ex. 3  llista de tasques"       "200" "$(codi "$B/api/ex03/tasques")"
prova "Ex. 3  tasca inexistent"        "404" "$(codi "$B/api/ex03/tasques/999999")"
prova "Ex. 4  cerca a MySQL"           "Víctor Català" "$(web "$B/ex04/llibres?titol=solitud")"
prova "Ex. 4  estadístiques"           "Rodoreda" "$(web "$B/api/ex04/estadistiques")"

pagina=$(web "$B/ex05/prestecs")
id=$(sed -n 's/.*value="\([0-9]*\)"[^>]*>Solitud .*/\1/p' <<<"$pagina" | head -1)
prova "Ex. 5  llibre sense exemplars"  "No queden exemplars" \
  "$(web -L --data-urlencode "_csrf=$(csrf /ex05/prestecs)" -d "llibreId=$id" -d soci=Prova "$B/ex05/prestecs")"
prova "Ex. 6  consulta a MongoDB"      "Imprescindible" "$(web "$B/api/ex06/ressenyes?etiqueta=muntanya")"
prova "Ex. 6  agregació"               '"mitjana":' "$(web "$B/api/ex06/ressenyes/mitjanes")"
prova "Ex. 10 cursos a MySQL"         "Curs nou" "$(web "$B/ex10/cursos")"
prova "Ex. 10 curs inexistent"        "404" "$(codi "$B/ex10/cursos/999999")"
prova "Ex. 7  privat sense sessió"     "302" "$(codi "$B/ex07/privat")"
prova "Ex. 7  login"                   "Benvingut" \
  "$(web -L --data-urlencode "_csrf=$(csrf /ex07/login)" -d username=anna --data-urlencode "password=$DEMO_PASSWORD" "$B/ex07/login")"
prova "Ex. 7  anna no és admin"        "403" "$(codi -b "$GALETES" "$B/ex07/admin")"
prova "Ex. 8  notes pròpies"           "Les meves notes" "$(web "$B/ex08/notes")"
prova "Ex. 8  totes les notes"         "403" "$(codi -b "$GALETES" "$B/ex08/notes/totes")"
prova "Ex. 9  sense token"             "401" "$(codi "$B/api/ex09/perfil")"
prova "Ex. 9  perfil amb token"        '"anna"' "$(web -H "Authorization: Bearer $(token anna)" "$B/api/ex09/perfil")"
prova "Ex. 9  anna no és admin"        "403" "$(codi -H "Authorization: Bearer $(token anna)" "$B/api/ex09/admin")"
prova "Ex. 9  admin"                   "200" "$(codi -H "Authorization: Bearer $(token admin)" "$B/api/ex09/admin")"
prova "Ex. 11 pàgina de Google"       "200" "$(codi "$B/ex11")"
prova "Ex. 11 perfil sense sessió"    "302" "$(codi "$B/ex11/perfil")"
prova "Ex. 12 botiga"                 "El carretó és buit" "$(curl -s -m 10 "$B/ex12/botiga")"
web -o /dev/null --data-urlencode "_csrf=$(csrf /ex12/botiga)" -d producte=LLIBRETA "$B/ex12/botiga/afegir"
prova "Ex. 12 carretó a la sessió"    "Llibreta" "$(web "$B/ex12/botiga" | sed -n '/<h2>Carret/,$p')"
prova "Ex. 13 fitxers"                "200" "$(codi "$B/ex13/fitxers")"
prova "Ex. 13 rebutja el que no toca" "Només s" \
  "$(web -L --form-string "_csrf=$(csrf /ex13/fitxers)" -F "fitxer=@README.md;type=application/pdf" "$B/ex13/fitxers")"
prova "Ex. 14 pàgina del temps"       "200" "$(codi "$B/ex14/temps")"
if [ "$(codi "$B/ex14/temps?ciutat=BARCELONA")" = 200 ]; then echo "OK     Ex. 14 API externa"
else echo "AVÍS   Ex. 14 no s'ha pogut consultar Open-Meteo: comprova la connexió a internet"; fi

echo
if [ "$errors" -eq 0 ]; then echo "Tot correcte"; else echo "$errors proves han fallat"; exit 1; fi
