# syntax=docker/dockerfile:1
FROM eclipse-temurin:17.0.21.1_2-jdk-alpine-3.24 AS compilacion
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:17.0.21.1_2-jre-alpine-3.24
WORKDIR /app
RUN addgroup -S municipio && adduser -S -G municipio municipio \
    && mkdir archivos && chown municipio:municipio archivos
COPY --from=compilacion /app/target/municipio-*.jar app.jar
USER municipio
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=3 \
    CMD wget -qO /dev/null http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
