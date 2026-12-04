
# Build stage
FROM maven:3.10.2-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

RUN chmod +x mvnw

COPY src src

RUN ./mvnw -B -DskipTests package

# Runtime stage
FROM eclipse-temurin:25-jre-noble

WORKDIR /app

COPY --from=build /app/target/fm-commerce-backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
