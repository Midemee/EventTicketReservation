#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

git pull --ff-only
docker compose up -d --build
docker image prune -f

for i in $(seq 1 30); do
  if curl -sf http://localhost:8080/actuator/health > /dev/null; then
    echo "Deployed: backend is UP"
    exit 0
  fi
  sleep 5
done

echo "Backend did not become healthy"
docker compose logs --tail=50 backend
exit 1
