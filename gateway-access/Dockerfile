FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY gateway-common ./gateway-common
COPY gateway-device ./gateway-device
COPY gateway-access ./gateway-access
COPY gateway-infra ./gateway-infra
COPY gateway-rule ./gateway-rule
COPY gateway-admin ./gateway-admin
COPY gateway-analytics ./gateway-analytics
RUN mvn -pl gateway-access -am package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/gateway-access/target/gateway-access-0.0.1-SNAPSHOT-exec.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar", "--spring.profiles.active=docker"]
