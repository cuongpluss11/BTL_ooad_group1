FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends libarchive-tools && rm -rf /var/lib/apt/lists/*
RUN groupadd -r nckh && useradd -r -g nckh nckh && mkdir -p /var/nckh/files && chown -R nckh:nckh /var/nckh
COPY --from=build /build/target/nckh-demo-1.0.0.jar app.jar
USER nckh
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
