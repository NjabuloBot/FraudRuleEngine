FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Copy the built jar file from the target directory
COPY target/*.jar app.jar

EXPOSE 8000

ENTRYPOINT ["java", "-jar", "app.jar"]
