FROM gradle:8.11.1-jdk21 AS build
WORKDIR /workspace
COPY settings.gradle build.gradle ./
COPY api-server ./api-server
RUN gradle :api-server:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/api-server/build/libs/api-server-1.0.0.jar app.jar
EXPOSE 3001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]