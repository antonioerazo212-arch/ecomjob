# Performance Tests - Auth & Security Flows (k6)

Este directorio contiene pruebas de carga alineadas con la arquitectura actual:

- `accessToken` corto
- `refreshToken` rotativo
- `logout` con revocación inmediata por blacklist `jti`
- gateway con rate limit en `/authenticate` y `/refresh`

## Archivos

- `auth-scenarios.js`
- `auth-login-thresholds.js`
- `auth-rps-stress.js`

## 1) `auth-scenarios.js`

Prueba flujos end-to-end con 2 escenarios:

- `login_refresh_logout_mix`
  - login
  - acceso a `notification`
  - refresh opcional
  - logout opcional
  - verificación de rechazo del token revocado en `notification`

- `register_and_auth`
  - register
  - authenticate
  - acceso a `notification`

### Variables disponibles

- `AUTH_BASE_URL` (default `http://localhost:8080/api/v1/auth`)
- `NOTIFICATION_URL` (default `http://localhost:8080/api/v1/notification/test`)
- `TEST_MODE` (`security` | `capacity`, default `security`)
- `DEFAULT_PASSWORD` (default `123456`)
- `PREPARE_USERS` (default `120`)
- `SLEEP_SECONDS` (default `0.5`)
- `MIX_VUS` (default `4`)
- `MIX_DURATION` (default `45s`)
- `REGISTER_VUS` (default `2`)
- `REGISTER_DURATION` (default `30s`)
- `REGISTER_START` (default `5s`)

### Métricas custom relevantes

- `auth_200_rate`
- `auth_expected_rate`
- `refresh_200_rate`
- `refresh_expected_rate`
- `logout_200_rate`
- `revoked_rejected_rate`
- `auth_429_count`

### Ejecutar

```bash
k6 run performance-test/auth/auth-scenarios.js
```

Ejemplo más agresivo:

```bash
PREPARE_USERS=300 MIX_VUS=12 MIX_DURATION=2m REGISTER_VUS=4 k6 run performance-test/auth/auth-scenarios.js
```

Ejemplo modo capacidad (trata 429 como no esperado):

```bash
TEST_MODE=capacity PREPARE_USERS=300 MIX_VUS=12 MIX_DURATION=2m k6 run performance-test/auth/auth-scenarios.js
```

## 2) `auth-login-thresholds.js`

Prueba controlada de login con thresholds y refresh opcional.

Incluye métricas de éxito y contabiliza `429` (rate limiting del gateway).

### Variables disponibles

- `AUTH_BASE_URL` (default `http://localhost:8080/api/v1/auth`)
- `TEST_MODE` (`security` | `capacity`, default `security`)
- `DEFAULT_PASSWORD` (default `123456`)
- `PREPARE_USERS` (default `120`)
- `TARGET_VUS` (default `4`)
- `RAMP_UP` (default `20s`)
- `STEADY` (default `60s`)
- `RAMP_DOWN` (default `20s`)
- `SLEEP_SECONDS` (default `0.5`)
- `REFRESH_RATIO` (default `0.5`)

### Thresholds actuales

- `http_req_failed < 5%`
- `http_req_duration p95 < 1500ms`
- `http_req_duration avg < 900ms`
- `auth_success_rate > 85%`
- `refresh_success_rate > 80%`

### Ejecutar

```bash
k6 run performance-test/auth/auth-login-thresholds.js
```

Modo capacidad:

```bash
TEST_MODE=capacity TARGET_VUS=12 SLEEP_SECONDS=0.3 k6 run performance-test/auth/auth-login-thresholds.js
```

Ejemplo para forzar rate-limit:

```bash
TARGET_VUS=30 SLEEP_SECONDS=0 PREPARE_USERS=300 k6 run performance-test/auth/auth-login-thresholds.js
```

## Notas operativas

- Si elevas mucho VUs desde una sola IP, verás `429` por diseño (protección del gateway).
- Para resultados estables de latencia, comienza con `TARGET_VUS` bajo y escala gradualmente.
- El entorno debe estar arriba con `gateway`, `user-service`, `notification`, `redis` y `mysql`.

## 3) `auth-rps-stress.js`

Stress test por RPS para encontrar techo de capacidad del entrypoint (Nginx LB -> Gateway).

Este script usa `ramping-arrival-rate` y escala peticiones por segundo en etapas.

### Variables disponibles

- `AUTH_BASE_URL` (default `http://localhost:8080/api/v1/auth`)
- `START_RPS` (default `10`)
- `RPS_STAGES` (default `30:30,60:30,120:30,200:30`)
  - formato: `targetRps:duracionSegundos`
- `PRE_ALLOCATED_VUS` (default `100`)
- `MAX_VUS` (default `600`)

### Métricas custom

- `rps_auth_200_rate`
- `rps_auth_429_rate`
- `rps_auth_5xx_rate`
- `rps_auth_429_count`

### Ejecutar

Escalado progresivo:

```bash
k6 run performance-test/auth/auth-rps-stress.js
```

Escenario agresivo:

```bash
START_RPS=50 RPS_STAGES=100:30,200:30,400:30,800:30 PRE_ALLOCATED_VUS=200 MAX_VUS=2000 k6 run performance-test/auth/auth-rps-stress.js
```
