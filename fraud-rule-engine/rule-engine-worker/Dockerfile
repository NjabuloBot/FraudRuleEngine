FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Copy the built jar file from the target directory
COPY target/*.jar app.jar

# Worker is not an HTTP service, no exposed port

ENTRYPOINT ["java", "-jar", "app.jar"]
