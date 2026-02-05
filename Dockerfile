# 1. Usamos una versión de Gradle más moderna (8.11 o superior)
FROM gradle:8.11-jdk21-alpine AS build

# 2. Definimos el directorio de trabajo
WORKDIR /home/gradle/src

# 3. Copiamos los archivos
COPY --chown=gradle:gradle . .

# 4. Permisos
RUN chmod +x gradlew

# 5. Compilación
RUN gradle buildFatJar --no-daemon

# 6. Imagen final
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 7. Copiamos el JAR generado
COPY --from=build /home/gradle/src/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Xmx256M", "-jar", "app.jar"]