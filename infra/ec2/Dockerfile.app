# Runtime-only image for any Spring Boot service; the jar is built on the host by scripts/aws/build-and-push.sh
FROM eclipse-temurin:21-jre
ARG JAR
COPY ${JAR} /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
