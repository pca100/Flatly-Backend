# 1. Fase de compilación - Actualizamos a Gradle 8.12 para cumplir requisitos
FROM gradle:8.12-jdk21 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src

# Usamos buildFatJar que es el estándar de Ktor para generar el ejecutable completo
RUN gradle buildFatJar --no-daemon 

# 2. Fase de ejecución
FROM eclipse-temurin:21-jre-jammy
EXPOSE 8080
WORKDIR /app

# Copiamos el FatJar (el que pesa más y tiene todas las dependencias)
COPY --from=build /home/gradle/src/build/libs/*-all.jar /app/backend.jar

ENTRYPOINT ["java", "-jar", "/app/backend.jar"]