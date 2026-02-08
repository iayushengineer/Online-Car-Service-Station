# Build stage (use non-Alpine for ARM64/Apple Silicon and cloud builders)
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Copy Maven wrapper and pom
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Download dependencies (cached unless pom changes)
RUN ./mvnw dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN ./mvnw package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# Create non-root user (Debian-style)
RUN groupadd appgroup && useradd -g appgroup appuser
USER appuser

# Copy JAR from build stage (Spring Boot fat JAR)
COPY --from=build /app/target/car-service-backend-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
