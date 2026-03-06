FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app

# Copy gradle wrapper and project files
COPY gradlew .
COPY gradle/ gradle/
COPY build.gradle settings.gradle ./
COPY src/ src/

# Build the application using the application plugin's installDist task
# This creates a runnable distribution with all dependencies in build/install/gemini-shim
RUN ./gradlew installDist --no-daemon

# Create a lightweight runtime image
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Copy the runnable distribution from the build stage
COPY --from=build /app/build/install/gemini-shim /app/

# The application plugin creates a bin script named after the project ("gemini-shim")
CMD ["/app/bin/gemini-shim"]
