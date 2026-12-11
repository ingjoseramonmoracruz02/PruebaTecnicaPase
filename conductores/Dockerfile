# ---------- Etapa 1: compilación ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# La librería compartida se instala primero en el repositorio local de Maven
COPY commons/ commons/
RUN mvn -q -f commons/pom.xml clean install -DskipTests

COPY conductores/ conductores/
RUN mvn -q -f conductores/pom.xml clean package -DskipTests

# ---------- Etapa 2: ejecución (imagen ligera, solo JRE) ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/conductores/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
