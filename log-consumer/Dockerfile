FROM gradle:8.11.1-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY log-consumer ./log-consumer
RUN gradle :log-consumer:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/log-consumer/build/libs/log-consumer-1.0.0.jar app.jar
EXPOSE 3003
ENTRYPOINT ["java", "-jar", "/app/app.jar"]