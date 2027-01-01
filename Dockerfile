# Stage 1: Build JAR voi Maven & JDK 25
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:resolve || true
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Runtime image nhe
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
