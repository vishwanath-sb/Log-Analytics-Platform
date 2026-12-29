FROM gradle:8.11.1-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY log-producer ./log-producer
RUN gradle :log-producer:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/log-producer/build/libs/log-producer-1.0.0.jar app.jar
EXPOSE 3002
ENTRYPOINT ["java", "-jar", "/app/app.jar"]