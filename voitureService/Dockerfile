# ---- Build stage: compile and package with Maven ----
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app

COPY ./pom.xml .
RUN mvn -B dependency:go-offline

COPY ./src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
ARG JAR_FILE=target/*.jar
COPY --from=builder /app/${JAR_FILE} voiture-service.jar
ENTRYPOINT ["java","-jar","/voiture-service.jar"]
