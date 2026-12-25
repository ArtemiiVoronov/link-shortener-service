FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package
 
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app && mkdir data && chown app:app data
COPY --from=build /build/target/link-shortener-service-1.0-SNAPSHOT.jar app.jar
USER app
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]
