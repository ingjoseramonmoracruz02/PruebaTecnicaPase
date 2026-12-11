# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY gateway/ gateway/
RUN mvn -q -f gateway/pom.xml clean package -DskipTests

# ---------- Etapa 2: ejecución (imagen ligera, solo JRE) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/gateway/target/*.jar app.jar
EXPOSE 8090
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
