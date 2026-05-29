# Use official OpenJDK 21 slim image as base
FROM openjdk:21-slim

# Set working directory
WORKDIR /app

# Copy the JAR file from the build context
COPY target/taskTracker-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8080
EXPOSE 8080

# Set environment variables
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/info || exit 1

# Run the application
ENTRYPOINT exec java $JAVA_OPTS -jar app.jar

