# Kubernetes Starter - Ecomjob

Este directorio es un punto de partida para correr la misma arquitectura en Kubernetes manteniendo `docker-compose` para desarrollo local.

## Estructura

- `base/`
  - Namespace, ConfigMap, Secret
  - Consul, Redis, MySQL
  - Nginx LB
  - Redis Exporter, Node Exporter, Prometheus, Grafana
  - User Service, Notification, Gateway
  - Ingress
  - HPA (gateway, user-service, notification)

## Prerrequisitos

- Kubernetes local (Kind o Minikube)
- `kubectl`
- `kustomize` (o `kubectl apply -k`)
- Ingress NGINX Controller instalado en el cluster
- Metrics Server (para HPA)

## 1) Construir imagenes

Ejemplo local:

```bash
docker build -t ecomjob/gateway-service:local ./gateway-service
docker build -t ecomjob/user-service:local ./user-service
docker build -t ecomjob/notification:local ./notification
```

Si usas Kind, carga imagenes al cluster:

```bash
kind load docker-image ecomjob/gateway-service:local
kind load docker-image ecomjob/user-service:local
kind load docker-image ecomjob/notification:local
```

Si tu cluster no tiene salida a internet, tambien precarga imagenes base:

```bash
kind load docker-image hashicorp/consul:1.19
kind load docker-image mysql:8.0
kind load docker-image redis:7-alpine
kind load docker-image nginx:1.27-alpine
kind load docker-image oliver006/redis_exporter:v1.72.0
kind load docker-image prom/node-exporter:v1.8.2
kind load docker-image prom/prometheus:v2.55.1
kind load docker-image grafana/grafana:11.2.2
```

Atajo recomendado (build + pull + load para Kind):

```bash
./infrastructure/k8s/build-and-load-images.sh
# o con nombre de cluster
./infrastructure/k8s/build-and-load-images.sh <cluster-name>
```

Atajo para levantar/reconectar todo despues de reiniciar maquina:

```bash
./infrastructure/k8s/up.sh
# o con nombre de cluster
./infrastructure/k8s/up.sh cluster-ecomjob
```

## 2) Ajustar secretos

Editar:

- `base/secret.yaml`

Especialmente:

- `JWT_SECRET`

## 3) Desplegar

```bash
kubectl apply -k infrastructure/k8s/base
```

## 4) Verificar

```bash
kubectl -n ecomjob get pods
kubectl -n ecomjob get svc
kubectl -n ecomjob get ingress
kubectl -n ecomjob get hpa
kubectl -n ecomjob get daemonset
```

## 5) Probar acceso

Acceso local fijo (sin `port-forward`) con `kind-config.yaml`:

```bash
# recrear cluster para aplicar extraPortMappings
kind delete cluster --name cluster-ecomjob
kind create cluster --name cluster-ecomjob --config infrastructure/k8s/kind-config.yaml
kubectl config use-context kind-cluster-ecomjob
```

URLs locales:

- Gateway: `http://localhost:8080`
- Grafana: `http://localhost:3000`
- Consul: `http://localhost:8500` (`/ui` para interfaz)

Con host local (si usas ingress + host rule):

```bash
# agregar en /etc/hosts
# <INGRESS_IP> ecomjob.local
curl http://ecomjob.local/actuator/health
```

Para test rapido sin host:

```bash
kubectl -n ecomjob port-forward svc/gateway 8080:8080
curl -X POST http://localhost:8080/api/v1/auth/authenticate \\
  -H 'Content-Type: application/json' \\
  -d '{\"username\":\"demo\",\"password\":\"demo\"}'
```

## Notas

- Esta base conserva Consul para compatibilidad con el perfil actual de Spring (`docker`).
- En una fase siguiente se puede crear perfil `k8s` para eliminar dependencia de Consul y usar DNS nativo de Kubernetes.
- MySQL/Redis estan en modo single instance de arranque; para produccion usar HA gestionado.
