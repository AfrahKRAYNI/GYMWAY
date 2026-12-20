# syntax=docker/dockerfile:1
# Le module à construire sera  passé en argument : --build-arg MODULE=services/user-service

FROM maven:3.9-eclipse-temurin-21 AS build
ARG MODULE
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -Daether.transport.http.retryHandler.count=6 \
        -Daether.transport.http.retryHandler.interval=10000 \
        -pl ${MODULE} -am package -DskipTests \
 && cp ${MODULE}/target/*.jar /app.jar

FROM eclipse-temurin:21-jre
COPY --from=build /app.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
