# ---- Build stage: compile and package with Maven ----
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

# Dependencies first so the layer is cached when only the source changes
COPY ./pom.xml .
RUN mvn -B dependency:go-offline

COPY ./src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage: lightweight JRE, only the jar ----
FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
ARG JAR_FILE=target/*.jar
COPY --from=builder /app/${JAR_FILE} client-service.jar
ENTRYPOINT ["java","-jar","/client-service.jar"]
