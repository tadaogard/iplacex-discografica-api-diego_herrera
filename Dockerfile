# Stage 1: Compilación con Gradle y JDK 17
FROM gradle:8-jdk17 AS build
WORKDIR /app

# Copiar los archivos de configuración y el código fuente
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY src ./src

# Generar el archivo .war omitiendo los tests para agilizar el build
RUN gradle bootWar --no-daemon -x test

# Stage 2: Ejecución con OpenJDK 17
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copiar el archivo discografia-1.war generado en el Stage 1
COPY --from=build /app/build/libs/discografia-1.war app.war

# Exponer el puerto estándar de Spring Boot
EXPOSE 8080

# Ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.war"]