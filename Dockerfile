# Build stage
FROM gradle:9-jdk21 AS builder
WORKDIR /app

COPY settings.gradle build.gradle ./
COPY src ./src

RUN gradle --no-daemon clean bootJar

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN useradd --system --uid 10001 spring
COPY --from=builder /app/build/libs/*.jar app.jar

USER spring
EXPOSE 8080

# Render provides PORT; application.properties uses it with an 8080 fallback.
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
