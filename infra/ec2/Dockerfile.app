# Runtime-only image; the jar is built on the host by scripts/aws/build-and-push.sh
FROM eclipse-temurin:21-jre
COPY Application/target/Application-1.0.0-RC-SNAPSHOT.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
