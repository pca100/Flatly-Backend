FROM ubuntu:latest
LABEL authors="pablo"

ENTRYPOINT ["top", "-b"]

# Usa una imagen de Gradle para compilar el código
FROM gradle:8.5-jdk21-alpine AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
# Crea el archivo ejecutable (.jar)
RUN ./gradlew buildFatJar --no-daemon

# Usa una imagen de Java muy ligera para ejecutarlo
FROM eclipse-temurin:21-jre-alpine
EXPOSE 8080
COPY --from=build /home/gradle/src/build/libs/*.jar /app/backend.jar
# Limita la memoria para que tu PC no sufra
ENTRYPOINT ["java", "-Xmx256M", "-jar", "/app/backend.jar"]