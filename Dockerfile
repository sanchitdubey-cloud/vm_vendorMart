# Multi-stage Dockerfile for vm_vendorMart (Spring Boot 3.5 + Java 25)
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app

# Cache Maven dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copy source and build executable jar
COPY src ./src
RUN mvn -B clean package -DskipTests

# Lightweight runtime image
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Install curl for optional healthchecks
RUN apk add --no-cache curl

COPY --from=builder /app/target/vm-vendormart.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
