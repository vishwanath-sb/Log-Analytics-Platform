FROM gradle:8.11.1-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY load-generator ./load-generator
RUN gradle :load-generator:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/load-generator/build/libs/load-generator-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]