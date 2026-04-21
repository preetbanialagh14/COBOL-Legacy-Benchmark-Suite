# syntax=docker/dockerfile:1.6
# ---------- Build stage ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/inquiry-service-*.jar /app/inquiry-service.jar

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --retries=3 CMD \
    wget --quiet --tries=1 --spider http://localhost:8080/api/v1/inquiry/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/inquiry-service.jar"]
