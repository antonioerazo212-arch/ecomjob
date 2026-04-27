#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/../.." && pwd)"
BASE_DIR="${SCRIPT_DIR}/base"

CLUSTER_NAME="${1:-cluster-ecomjob}"
CONTEXT="kind-${CLUSTER_NAME}"

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Error: command '$1' is required but not found." >&2
    exit 1
  fi
}

require_cmd docker
require_cmd kind
require_cmd kubectl

if ! docker info >/dev/null 2>&1; then
  echo "Error: Docker daemon is not running. Start Docker and retry." >&2
  exit 1
fi

if kind get clusters | grep -qx "${CLUSTER_NAME}"; then
  echo "[1/4] kind cluster '${CLUSTER_NAME}' already exists."
else
  echo "[1/4] Creating kind cluster '${CLUSTER_NAME}'..."
  kind create cluster --name "${CLUSTER_NAME}" --config "${SCRIPT_DIR}/kind-config.yaml"
fi

echo "[2/4] Syncing kubeconfig/context..."
kind export kubeconfig --name "${CLUSTER_NAME}" >/dev/null
kubectl config use-context "${CONTEXT}" >/dev/null

echo "[3/4] Checking API server connectivity..."
kubectl --context "${CONTEXT}" --request-timeout=10s get nodes >/dev/null

echo "[4/4] Applying manifests..."
kubectl apply -k "${BASE_DIR}" --validate=false

echo
kubectl -n ecomjob get pods

echo
echo "Local endpoints:"
echo "- Gateway:  http://localhost:8080"
echo "- Grafana:  http://localhost:3000"
echo "- Consul:   http://localhost:8500/ui"
echo

echo "If service images changed, run:"
echo "  ${SCRIPT_DIR}/build-and-load-images.sh ${CLUSTER_NAME}"
