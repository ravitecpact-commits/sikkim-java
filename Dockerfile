# V17 insecure Docker configuration (deliberate): unpinned base, root user, secrets baked in, debug port, world-writable app
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21
WORKDIR /app
COPY --from=build /src/target/sikkim-java-0.1.0.jar app.jar
COPY .env /app/.env
COPY config/deploy_key.pem /app/deploy_key.pem
RUN chmod -R 777 /app
ENV DB_PASSWORD=Sikkim@2026
EXPOSE 8080 5005
ENTRYPOINT ["java", "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005", "-jar", "app.jar"]
