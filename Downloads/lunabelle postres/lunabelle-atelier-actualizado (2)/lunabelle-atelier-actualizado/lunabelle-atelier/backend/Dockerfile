# Etapa 1: compilación con Maven y JDK 21
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Se copian primero los archivos de dependencias para aprovechar la caché de Docker.
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY src/ src/
RUN mvn -B -DskipTests clean package

# Etapa 2: ejecución con una imagen JRE más ligera.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# El proceso de la aplicación no se ejecuta como root.
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /app/target/*.jar /app/app.jar

USER spring:spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
