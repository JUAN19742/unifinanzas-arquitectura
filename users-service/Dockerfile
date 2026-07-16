# ---------- Build stage ----------
FROM gradle:8.10-jdk17 AS build
WORKDIR /workspace

# Copy the whole multi-module project: Gradle needs settings.gradle.kts and
# the sibling module present to resolve the build, even though we only run
# this module's tests/jar here.
COPY . .
RUN gradle :users-service:clean :users-service:bootJar --no-daemon

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/users-service/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
