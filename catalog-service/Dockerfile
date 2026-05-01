FROM gradle:8.14.2-jdk21 AS build

WORKDIR /app
COPY . .
RUN gradle build -x test

FROM amazoncorretto:21

WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
