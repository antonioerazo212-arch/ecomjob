# ===================== ETAPA 1: BUILD =====================
FROM gradle:8.14.2-jdk21 AS build

WORKDIR /app
COPY . .
RUN gradle build -x test

# ===================== ETAPA 2: RUN =====================
FROM amazoncorretto:21

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
