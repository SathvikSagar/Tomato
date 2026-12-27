
# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration first for dependency caching
COPY pom.xml .

# Download dependencies with retries
RUN for i in 1 2 3 4 5; do \
    mvn -B -ntp dependency:go-offline && break; \
    if [ "$i" -eq 5 ]; then exit 1; fi; \
    sleep $((i * 15)); \
    done

# Copy application source
COPY src ./src

# Build with retries
RUN for i in 1 2 3 4 5; do \
    mvn -B -ntp -DskipTests package && break; \
    if [ "$i" -eq 5 ]; then exit 1; fi; \
    sleep $((i * 15)); \
    done

# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
