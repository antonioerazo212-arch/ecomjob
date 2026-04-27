# System Design - Diagrama de Arquitectura

Este documento resume la arquitectura del sistema a nivel de componentes, flujos principales y dependencias de infraestructura.

## Diagrama (Mermaid)

```mermaid
flowchart TB
  Client[Cliente Web / Mobile / Postman / k6]

  subgraph Edge[Edge Layer]
    LB[Nginx / API Gateway :8080]
  end

  subgraph Core[Servicios Core]
    GW[Gateway Service]
    US[User Service]
    NS[Notification Service]
  end

  subgraph Data[Data Layer]
    MYSQL[(MySQL 8)]
    REDIS[(Redis 7)]
    CONSUL[(Consul - Service Discovery)]
  end

  subgraph Obs[Observabilidad]
    PROM[Prometheus]
    GRAF[Grafana]
    REXP[Redis Exporter]
    NEXP[Node Exporter]
  end

  Client --> LB --> GW
  GW --> US
  GW --> NS

  US --> MYSQL
  US --> REDIS
  NS --> REDIS

  GW --> CONSUL
  US --> CONSUL
  NS --> CONSUL

  PROM --> GW
  PROM --> US
  PROM --> NS
  PROM --> REXP
  PROM --> NEXP
  GRAF --> PROM
```

## Diagrama (ASCII)

```text
                +-----------------------------+
                | Cliente Web/Mobile/Postman |
                +--------------+--------------+
                               |
                               v
                       +-------+--------+
                       | Nginx / Edge   |
                       | LB / API GW    |
                       +-------+--------+
                               |
                               v
                       +-------+--------+
                       |   Gateway      |
                       +---+--------+---+
                           |        |
                           v        v
                   +-------+--+  +--+--------+
                   | UserSvc |  | NotifSvc  |
                   +----+----+  +----+-------+
                        |             |
          +-------------+             +-----------+
          v                                       v
   +------+-------+                         +-----+------+
   |  MySQL 8     |                         |  Redis 7   |
   +--------------+                         +------------+
          ^
          |
   +------+------+
   |  Consul     |
   +-------------+

   Observabilidad:
   Prometheus -> Grafana
   Redis Exporter -> Prometheus
   Node Exporter  -> Prometheus
```

## Explicación breve

- El cliente ingresa por el edge layer, que hace balanceo y enruta al gateway.
- El gateway orquesta y aplica reglas comunes antes de delegar en los servicios core.
- User Service persiste en MySQL y usa Redis para tokens/blacklist; Notification Service usa Redis.
- Consul centraliza el service discovery para gateway y servicios.
- Prometheus recolecta métricas y Grafana visualiza dashboards; exporters exponen métricas del host y Redis.

## Flujo detallado

### 1) Entrada y enrutamiento
- El cliente envía la petición HTTP al `Nginx / Edge`.
- Nginx aplica reglas de routing y balanceo y reenvía la petición al `Gateway Service`.

### 2) Gateway y validaciones transversales
- El gateway centraliza validaciones comunes: autenticación JWT, logging, tracing y rate limiting (si aplica).
- Para resolver el servicio destino consulta **Consul** y obtiene la instancia disponible.

### 3) Ejecución en servicios core
- **User Service**
  - Procesa autenticación, registro, login y logout.
  - Persiste datos en **MySQL**.
  - Usa **Redis** para:
    - Guardar refresh tokens con TTL.
    - Mantener blacklist de `jti` (revocación).
- **Notification Service**
  - Procesa notificaciones.
  - Consulta **Redis** para validar si un token está revocado (cuando corresponde).

### 4) Respuesta al cliente
- El servicio core responde al gateway.
- El gateway retorna la respuesta a Nginx.
- Nginx responde al cliente.

### 5) Observabilidad
- Cada servicio expone métricas en `/actuator/prometheus`.
- **Prometheus** recolecta métricas de servicios y exporters.
- **Grafana** consume Prometheus para dashboards.
