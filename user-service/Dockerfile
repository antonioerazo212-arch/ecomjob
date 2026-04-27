# ===================== ETAPA 1: BUILD =====================
FROM gradle:8.14.2-jdk21 AS build

WORKDIR /app
COPY . .
RUN gradle build -x test

# ===================== ETAPA 2: RUN =====================
FROM amazoncorretto:21

WORKDIR /app

# Copiamos el jar desde la etapa de build
COPY --from=build /app/build/libs/*.jar app.jar

# Copiamos el script wait-for-it
COPY wait-for-it.sh wait-for-it.sh
RUN chmod +x wait-for-it.sh

EXPOSE 8082

# ENTRYPOINT que espera a MySQL y Consul antes de arrancar
ENTRYPOINT ["sh", "-c", "./wait-for-it.sh user-dbt:3306 --timeout=120 --strict && ./wait-for-it.sh consul:8500 --timeout=60 --strict && java -jar app.jar"]
