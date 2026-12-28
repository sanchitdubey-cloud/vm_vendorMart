# Multi-stage Dockerfile for MelaMitra / vm_vendorMart (Spring Boot 3.5 + Java 25)
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app

# Cache Maven dependencies first
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Copy source and build executable jar
COPY src ./src
RUN mvn -B clean package -DskipTests

# Lightweight hardened runtime image (non-root user + healthcheck)
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

RUN apk add --no-cache curl \
    && addgroup -S melamitra \
    && adduser -S melamitra -G melamitra \
    && mkdir -p /app/logs \
    && chown melamitra:melamitra /app/logs

COPY --from=builder --chown=melamitra:melamitra /app/target/vm-vendormart.jar app.jar

USER melamitra

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD curl -fsS http://127.0.0.1:${PORT:-8080}/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
