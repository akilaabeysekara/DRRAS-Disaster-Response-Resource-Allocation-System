# Build context is the DRRAS-Back-End directory. The image contains no .env file and no secrets.
# java -jar is not used: the classpath entry point keeps DrrasApplication as the normal command
# and lets Compose run DrrasSchemaMigrate as a different main class.

FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /src
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src
RUN chmod +x mvnw \
    && ./mvnw -B -DskipTests package \
    && mkdir -p /opt/drras \
    && cd /opt/drras \
    && jar xf /src/target/drras-0.0.1-SNAPSHOT.jar

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system drras \
    && useradd --system --gid drras --home-dir /app --shell /usr/sbin/nologin drras
WORKDIR /app
COPY --from=build --chown=drras:drras /opt/drras /app
USER drras
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "/app/BOOT-INF/classes:/app/BOOT-INF/lib/*"]
CMD ["lk.ijse.drras.DrrasApplication"]
HEALTHCHECK --interval=15s --timeout=5s --start-period=45s --retries=10 \
    CMD curl -fsS http://127.0.0.1:8080/actuator/health/readiness || exit 1
