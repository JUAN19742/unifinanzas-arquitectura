# ---------- Build stage ----------
FROM gradle:8.10-jdk17 AS build
WORKDIR /workspace

COPY . .
RUN gradle :unifinanzas:clean :unifinanzas:bootJar --no-daemon

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/unifinanzas/build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
