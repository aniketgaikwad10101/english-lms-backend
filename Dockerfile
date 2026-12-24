
# Java 21 runtime image
FROM eclipse-temurin:21-jre

# Working directory
WORKDIR /app

# Copy Spring Boot JAR
COPY target/English-LMS-0.0.1-SNAPSHOT.jar app.jar

# Application port
EXPOSE 8080

# Run Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
