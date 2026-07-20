# ---------- Build stage ----------
FROM gradle:8.10-jdk17 AS build
WORKDIR /workspace

COPY . .
RUN gradle :unifinanzas-service:clean :unifinanzas-service:bootJar --no-daemon

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/unifinanzas-service/build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
