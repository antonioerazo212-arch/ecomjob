#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/../.." && pwd)"

CLUSTER_NAME="${1:-kind}"

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Error: command '$1' is required but not found." >&2
    exit 1
  fi
}

require_cmd docker
require_cmd kind

if ! kind get clusters | grep -qx "${CLUSTER_NAME}"; then
  echo "Error: kind cluster '${CLUSTER_NAME}' does not exist." >&2
  echo "Available clusters:" >&2
  kind get clusters >&2 || true
  exit 1
fi

LOCAL_IMAGES=(
  "ecomjob/gateway-service:local"
  "ecomjob/user-service:local"
  "ecomjob/notification:local"
)

REMOTE_IMAGES=(
  "hashicorp/consul:1.19"
  "mysql:8.0"
  "redis:7-alpine"
  "nginx:1.27-alpine"
  "oliver006/redis_exporter:v1.72.0"
  "prom/node-exporter:v1.8.2"
  "prom/prometheus:v2.55.1"
  "grafana/grafana:11.2.2"
)

echo "[1/3] Building local service images..."
docker build -t "${LOCAL_IMAGES[0]}" "${ROOT_DIR}/gateway-service"
docker build -t "${LOCAL_IMAGES[1]}" "${ROOT_DIR}/user-service"
docker build -t "${LOCAL_IMAGES[2]}" "${ROOT_DIR}/notification"

echo "[2/3] Pulling base/infra images..."
for image in "${REMOTE_IMAGES[@]}"; do
  echo "  - docker pull ${image}"
  docker pull "${image}"
done

echo "[3/3] Loading images into kind cluster '${CLUSTER_NAME}'..."
for image in "${LOCAL_IMAGES[@]}" "${REMOTE_IMAGES[@]}"; do
  echo "  - kind load docker-image ${image} --name ${CLUSTER_NAME}"
  kind load docker-image "${image}" --name "${CLUSTER_NAME}"
done

echo "Done. Images are available in kind cluster '${CLUSTER_NAME}'."
