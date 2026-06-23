FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q -Dmaven.wagon.http.retryHandler.count=3
COPY src ./src
RUN mvn package -DskipTests -q -Dmaven.wagon.http.retryHandler.count=3

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S snapnest && adduser -S snapnest -G snapnest
COPY --from=build /app/target/*.jar app.jar
USER snapnest
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
