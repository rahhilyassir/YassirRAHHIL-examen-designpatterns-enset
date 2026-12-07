# syntax=docker/dockerfile:1

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY core/pom.xml core/pom.xml
COPY gui/pom.xml gui/pom.xml
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests install
COPY core/src core/src
COPY gui/src gui/src
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests install
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -pl gui dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib

FROM build AS tests
CMD ["mvn", "-B", "-ntp", "verify"]

FROM eclipse-temurin:21-jre AS demo
WORKDIR /app
RUN groupadd --system logistique && useradd --system --gid logistique logistique
COPY --from=build /workspace/core/target/logistique-core-1.0.0-SNAPSHOT.jar /app/demo.jar
USER logistique
ENTRYPOINT ["java", "-jar", "/app/demo.jar"]

FROM eclipse-temurin:21-jre AS gui
RUN apt-get update && apt-get install -y --no-install-recommends \
        libgtk-3-0t64 \
        libglib2.0-0t64 \
        libx11-6 \
        libxext6 \
        libxrender1 \
        libxtst6 \
        libxi6 \
        libxrandr2 \
        libfreetype6 \
        fontconfig \
        fonts-dejavu-core \
        xvfb \
        xauth \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
RUN groupadd --system logistique && useradd --system --gid logistique --create-home logistique
COPY --from=build /workspace/gui/target/logistique-gui-1.0.0-SNAPSHOT.jar /app/gui.jar
COPY --from=build /workspace/gui/target/lib /app/lib
USER logistique
ENTRYPOINT ["xvfb-run", "-a", "-s", "-screen 0 1280x800x24", "java", "-Dprism.order=sw", "-cp", "/app/gui.jar:/app/lib/*", "ma.enset.logistique.gui.LogistiqueLauncher"]
