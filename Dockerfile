# Etapa 1: compila amb Maven i el JDK
FROM maven:3.9-eclipse-temurin-25 AS compilacio
WORKDIR /projecte
# Primer només el pom: Docker reutilitza les dependències si no canvia
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src src
RUN mvn -B -ntp -DskipTests package

# Etapa 2: la imatge final només porta el JRE i el JAR
FROM eclipse-temurin:25-jre
WORKDIR /app
# La carpeta dels fitxers pujats ha de ser de l'usuari que executa l'aplicació
RUN useradd --system --no-create-home spring && mkdir fitxers && chown spring fitxers
COPY --from=compilacio /projecte/target/*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
