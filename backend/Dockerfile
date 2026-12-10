# Fase 1: compila il backend con Maven
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
# Scarica le dipendenze in uno strato a parte: se cambia solo il codice, non si riscaricano.
# dependency:resolve e non go-offline: go-offline scarica anche plugin mai usati dalla build
# (es. maven-antrun-plugin) e ogni download in più è un punto di rottura in più.
RUN ./mvnw -B -q dependency:resolve
COPY src src
RUN ./mvnw -B -q package -DskipTests

# Fase 2: esegue il jar con il solo runtime Java (immagine più leggera)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
