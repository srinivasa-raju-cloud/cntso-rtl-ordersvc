# ============================================================
# cntso-rtl-ordersvc  –  Multi-stage Dockerfile
# Image name  : cntso-rtl-acr.azurecr.io/cntso-rtl-ordersvc
# Build stage : eclipse-temurin:17-jdk-alpine  (compile + package)
# Run stage   : eclipse-temurin:17-jre-alpine  (minimal runtime)
# ============================================================

# ── Stage 1: Build ────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS build-stage

ARG BUILD_VERSION=local
ENV BUILD_VERSION=${BUILD_VERSION}

WORKDIR /workspace

COPY pom.xml .
RUN apk add --no-cache maven && mvn dependency:go-offline -B -q || true

COPY src ./src
RUN mvn clean package -DskipTests -B -q && \
    echo "Build complete — artifact: $(ls target/*.jar)"

# ── Stage 2: Runtime ──────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime-stage

LABEL maintainer="cntso-rtl-platform-engineering@contoso.com" \
      service="cntso-rtl-ordersvc" \
      version="${BUILD_VERSION}" \
      org.opencontainers.image.source="https://github.com/cntso-rtl/cntso-rtl-ordersvc"

# Non-root user (security best practice)
RUN addgroup -S cntso-rtl-group && \
    adduser  -S cntso-rtl-svc -G cntso-rtl-group

WORKDIR /app

COPY --from=build-stage /workspace/target/cntso-rtl-ordersvc-*.jar app.jar

USER cntso-rtl-svc

# Kubernetes probes via Spring Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -q --spider http://localhost:8080/actuator/health/readiness || exit 1

EXPOSE 8080

# JVM flags tuned for containerised workloads
ENV JAVA_OPTS="\
  -XX:+UseContainerSupport \
  -XX:MaxRAMPercentage=75.0 \
  -XX:+ExitOnOutOfMemoryError \
  -Djava.security.egd=file:/dev/./urandom \
  -Dspring.profiles.active=${SPRING_PROFILE:-default}"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
