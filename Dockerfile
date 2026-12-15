FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /project
COPY pom.xml ./
COPY amqp ./amqp
COPY clients ./clients
COPY customer ./customer
COPY fraud ./fraud
COPY notification ./notification
COPY eureka-server ./eureka-server
RUN mvn -B -ntp clean install
ARG SERVICE
RUN mvn -B -ntp -pl "$SERVICE" package spring-boot:repackage && cp "$SERVICE"/target/*.jar /app.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
