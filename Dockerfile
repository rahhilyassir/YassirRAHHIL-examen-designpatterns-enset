# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY core/pom.xml core/pom.xml
COPY gui/pom.xml gui/pom.xml
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package
COPY core/src core/src
COPY gui/src gui/src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package

FROM build AS tests
CMD ["mvn", "-B", "-ntp", "verify"]

FROM eclipse-temurin:21-jre AS demo
WORKDIR /app
RUN groupadd --system logistique && useradd --system --gid logistique logistique
COPY --from=build /workspace/core/target/logistique-core-1.0.0-SNAPSHOT.jar /app/demo.jar
USER logistique
ENTRYPOINT ["java", "-jar", "/app/demo.jar"]
