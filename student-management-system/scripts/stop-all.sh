#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
RUN_DIR="$REPO_ROOT/.run"

DOWN_INFRA=false
WIPE_VOLUMES=false

for arg in "$@"; do
  case "$arg" in
    --down-infra) DOWN_INFRA=true ;;
    --wipe-volumes) WIPE_VOLUMES=true ;;
    *) echo "Unknown argument: $arg"; exit 1 ;;
  esac
done

if [[ -d "$RUN_DIR" ]]; then
  shopt -s nullglob
  for pid_file in "$RUN_DIR"/*.pid; do
    svc="$(basename "$pid_file" .pid)"
    pid="$(cat "$pid_file")"
    if kill -0 "$pid" 2>/dev/null; then
      echo "Stopping $svc (PID $pid)..."
      kill -TERM "$pid" 2>/dev/null || true
      for _ in $(seq 1 15); do
        if ! kill -0 "$pid" 2>/dev/null; then
          break
        fi
        sleep 1
      done
      if kill -0 "$pid" 2>/dev/null; then
        echo "Force killing $svc (PID $pid)..."
        kill -KILL "$pid" 2>/dev/null || true
      fi
    fi
    rm -f "$pid_file"
  done
  shopt -u nullglob
fi

if [[ "$DOWN_INFRA" == "true" ]]; then
  if [[ "$WIPE_VOLUMES" == "true" ]]; then
    echo "Stopping Docker Compose and wiping volumes..."
    (cd "$REPO_ROOT" && docker compose down -v)
  else
    echo "Stopping Docker Compose (preserving volumes)..."
    (cd "$REPO_ROOT" && docker compose down)
  fi
fi

echo "All services stopped."

