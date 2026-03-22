# Use an official OpenJDK runtime as a parent image
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copy the wrapper and pom.xml first
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Convert CRLF to LF for the maven wrapper in case of Windows hosts
RUN sed -i 's/\r$//' mvnw
RUN chmod +x mvnw

# Download dependencies (cache layer)
RUN ./mvnw dependency:go-offline -B

# Copy the source code
COPY src ./src

# Build the application
RUN ./mvnw package -DskipTests

# Run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
