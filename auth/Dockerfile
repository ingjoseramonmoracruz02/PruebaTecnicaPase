# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY auth/ auth/
RUN mvn -q -f auth/pom.xml clean package -DskipTests

# ---------- Etapa 2: ejecución (imagen ligera, solo JRE) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/auth/target/*.jar app.jar
EXPOSE 9000
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
