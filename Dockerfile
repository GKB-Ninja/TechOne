# SETUP-03: builds and runs TechOne. You don't need Maven on your machine, the build happens in here.

# Build stage: compile and pack the app into one jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline
COPY src ./src
# Tests run in CI on every PR, so they are skipped here to keep local starts fast.
RUN mvn --batch-mode --no-transfer-progress package -DskipTests

# Run stage: only the Java runtime and the jar.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system techone
COPY --from=build /build/target/techone-*.jar app.jar
USER techone
EXPOSE 4567
CMD ["java", "-jar", "app.jar"]
