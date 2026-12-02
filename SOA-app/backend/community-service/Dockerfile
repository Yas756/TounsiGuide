FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TOUNSIGUIDE_MEDIA_DIR=/data/media
RUN mkdir -p /data/media
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8081
VOLUME ["/data/media"]
ENTRYPOINT ["java", "-jar", "app.jar"]
