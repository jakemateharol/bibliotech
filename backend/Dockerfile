# syntax=docker/dockerfile:1
# ---------- Etapa 1: compilación con JDK 21 ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Primero solo el pom: la capa de dependencias se reutiliza mientras pom.xml no cambie.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
# Las pruebas ya se ejecutan en el CI; aquí solo se empaqueta.
RUN ./mvnw -B -q -DskipTests package && cp target/bibliotech_v2-*.jar app.jar

# ---------- Etapa 2: ejecución solo con JRE y usuario sin privilegios ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /app/app.jar app.jar
USER app

ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
