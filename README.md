# Ecomjob Microservices Platform

Plataforma de microservicios orientada a autenticación y seguridad API con enfoque en escalabilidad, observabilidad y operación real.

## Resumen Ejecutivo

Este proyecto implementa una arquitectura de microservicios con:

- Nginx LB + API Gateway como capa de entrada y enrutamiento.
- Autenticación JWT con access token corto + refresh token rotativo.
- Revocación inmediata post-logout usando blacklist por `jti` en Redis.
- Service discovery con Consul.
- Observabilidad completa con Prometheus + Grafana + exporters.
- Pruebas de performance con k6.

## Tecnologías Utilizadas

### Backend

- Java 21
- Spring Boot 3.3.x
- Spring Security
- Spring Data JPA
- Spring Data Redis
- Spring Cloud Gateway
- Spring Cloud Consul Discovery
- JWT (`jjwt`)

### Data & Infra

- MySQL 8
- Redis 7
- Consul
- Docker / Docker Compose

### Observabilidad

- Spring Actuator
- Micrometer + Prometheus Registry
- Prometheus
- Grafana
- Redis Exporter
- Node Exporter

### Testing

- k6

## Servicios y Responsabilidades

### `gateway-service`

- Capa de gateway interna detrás de `nginx-lb`.
- Enrutamiento a microservicios (`/api/v1/auth/**`, `/api/v1/notification/**`).
- Rate limiting por IP para endpoints sensibles (`authenticate`, `refresh`).
- Propagación de `X-Request-Id` para trazabilidad.

### `nginx-lb`

- Entry point público en `http://localhost:8080`.
- Reverse proxy/balanceador hacia réplicas de `gateway-service`.

### `user-service`

- Registro de usuarios y roles.
- Login (`authenticate`) y emisión de:
  - `accessToken` (corto, stateless)
  - `refreshToken` (rotativo, almacenado en Redis)
- Refresh de sesión (`/api/v1/auth/refresh`).
- Logout (`/api/v1/auth/logout`) con:
  - revocación de refresh token
  - revocación inmediata del access token vía blacklist `jti` en Redis
- Endpoints protegidos por scopes (`SCOPE_*`).

### `notification`

- Endpoint protegido para validar autorización entre servicios.
- Validación JWT (firma, issuer, audience, exp).
- Rechazo de access tokens revocados consultando blacklist `jti` en Redis.
- Seguridad por scopes (`SCOPE_notification:read`).

### `consul`

- Registro y descubrimiento de servicios internos.

### `redis`

- Store de refresh tokens.
- Blacklist de `jti` para revocación inmediata de access tokens.

### `prometheus`

- Recolección de métricas de servicios y exporters.

### `grafana`

- Visualización de métricas y dashboards operativos.

### `redis-exporter`

- Métricas de Redis para Prometheus.

### `node-exporter`

- Métricas de VM/host (CPU, memoria, disco).

## Diagramas de Arquitectura

Diagrama detallado versionado:
- [`docs/architecture/current-architecture.md`](docs/architecture/current-architecture.md)

### 1) Topología completa

```mermaid
flowchart LR
    C[Cliente / Frontend / Postman / k6] --> LB[Nginx LB :8080]
    LB --> G[Gateway Service]

    G --> U[User Service]
    G --> N[Notification Service]

    U --> MY[(MySQL)]
    U --> R[(Redis)]
    N --> R

    G --> CS[(Consul)]
    U --> CS
    N --> CS

    P[Prometheus :9090] --> G
    P --> U
    P --> N
    P --> RE[Redis Exporter :9121]
    P --> NE[Node Exporter :9100]

    GF[Grafana :3000] --> P
```

### 2) Flujo de autenticación y sesión

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant Gateway
    participant UserService
    participant Redis
    participant Notification

    Client->>Gateway: POST /api/v1/auth/authenticate
    Gateway->>UserService: authenticate(username, password)
    UserService->>Redis: save refreshToken (TTL)
    UserService-->>Client: accessToken + refreshToken

    Client->>Gateway: GET /api/v1/notification/test + accessToken
    Gateway->>Notification: forward request
    Notification->>Redis: check blacklist(jti)
    Notification-->>Client: 200 OK

    Client->>Gateway: POST /api/v1/auth/logout + accessToken + refreshToken
    Gateway->>UserService: logout
    UserService->>Redis: revoke refreshToken
    UserService->>Redis: blacklist jti(accessToken)
    UserService-->>Client: 200 Logged out

    Client->>Gateway: GET /api/v1/notification/test + mismo accessToken
    Gateway->>Notification: forward request
    Notification->>Redis: check blacklist(jti) = true
    Notification-->>Client: 401/403
```

### 3) Flujo de observabilidad

```mermaid
flowchart LR
    subgraph Apps
      G[Gateway]
      U[User Service]
      N[Notification]
      REX[Redis Exporter]
      NEX[Node Exporter]
    end

    P[Prometheus] --> G
    P --> U
    P --> N
    P --> REX
    P --> NEX

    GF[Grafana] --> P
```

### 4) Arquitectura Kubernetes actual (kind)

Estado relevado: `2026-03-05` (contexto `kind-cluster-ecomjob`)

- Nodos: `1`
- Pods totales: `24`
- Pods por namespace:
  - `ecomjob`: `15`
  - `kube-system`: `8`
  - `local-path-storage`: `1`

![Arquitectura Kubernetes actual](docs/architecture/k8s-architecture.svg)

## Endpoints API (v1)

Base URL: `http://localhost:8080`

### Auth

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/authenticate`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/check` (requiere token y scope)

### Notification

- `GET /api/v1/notification/test` (requiere token y scope `notification:read`)

## Seguridad Implementada

- JWT con claims de hardening: `iss`, `aud`, `exp`, `iat`, `jti`, `roles`, `scope`.
- Access token corto (`JWT_ACCESS_TOKEN_VALIDITY_SECONDS`, default 900s).
- Refresh token rotativo (`JWT_REFRESH_TOKEN_VALIDITY_SECONDS`, default 1209600s).
- Revocación inmediata post-logout por blacklist de `jti`.
- Rate limiting en gateway para proteger login y refresh.
- Correlation ID (`X-Request-Id`) propagado end-to-end.

## Observabilidad y Dashboards

### Endpoints

- Prometheus UI: `http://localhost:9090`
- Grafana UI: `http://localhost:3000`

### Dashboards provisionados

- `Ecomjob API Security`
- `Ecomjob Platform & Infra`

Incluyen métricas de:

- RPS, 401/403, 5xx, latencia p95.
- Throughput de endpoints auth.
- JVM CPU/Heap.
- Redis memory.
- VM CPU/RAM/Disco (node-exporter).

## Estructura de Proyecto

- `gateway-service/`
- `user-service/`
- `notification/`
- `infrastructure/docker/`
- `infrastructure/monitoring/prometheus/`
- `infrastructure/monitoring/grafana/`
- `performance-test/auth/`

## Levantar Entorno Local

```bash
cd infrastructure/docker
docker compose up -d --build
```

Escalar gateways (ejemplo 3 réplicas):

```bash
docker compose up -d --scale gateway=3
```

Verificar estado:

```bash
docker compose ps
```

## Variables de Entorno Relevantes (`infrastructure/docker/.env`)

- `PROFILE_V`
- `JWT_SECRET`
- `JWT_ISSUER`
- `JWT_AUDIENCE`
- `JWT_ACCESS_TOKEN_VALIDITY_SECONDS`
- `JWT_REFRESH_TOKEN_VALIDITY_SECONDS`
- `GRAFANA_ADMIN_USER`
- `GRAFANA_ADMIN_PASSWORD`

## Pruebas de Performance (k6)

Scripts:

- `performance-test/auth/auth-scenarios.js`
- `performance-test/auth/auth-login-thresholds.js`

Ejemplo:

```bash
PREPARE_USERS=20 k6 run performance-test/auth/auth-scenarios.js
```

## Roadmap Técnico (siguiente evolución)

- Dashboard de alertas con reglas Prometheus (SLO auth/latencia/error-rate).
- Trazas distribuidas (OpenTelemetry + Tempo/Jaeger).
- Migración a Authorization Server dedicado (OAuth2/OIDC) cuando aumente el dominio funcional.
