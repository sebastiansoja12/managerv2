FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY EventOutboxConnect EventOutboxConnect
RUN mvn -q -f EventOutboxConnect/pom.xml package -DskipTests

FROM quay.io/debezium/connect:3.7.1.Final

COPY --from=build /workspace/EventOutboxConnect/target/event-outbox-connect.jar /kafka/connect/event-outbox-connect/
