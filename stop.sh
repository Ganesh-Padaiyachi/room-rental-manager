#!/bin/bash
# Stop Paying Guests Manager (backend + frontend)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
PID_DIR="$ROOT/.run"
BACKEND_PID="$PID_DIR/backend.pid"
FRONTEND_PID="$PID_DIR/frontend.pid"

stop_pid() {
  local name="$1"
  local file="$2"
  if [[ -f "$file" ]]; then
    local pid
    pid="$(cat "$file")"
    if kill -0 "$pid" 2>/dev/null; then
      echo "Stopping $name (PID $pid)..."
      kill "$pid" 2>/dev/null || true
      # Also stop child processes (mvn/java, vite)
      pkill -P "$pid" 2>/dev/null || true
    fi
    rm -f "$file"
  fi
}

stop_pid "frontend" "$FRONTEND_PID"
stop_pid "backend" "$BACKEND_PID"

# Fallback: free ports if something was started manually
for port in 5173 8080; do
  pids="$(lsof -ti tcp:"$port" 2>/dev/null || true)"
  if [[ -n "$pids" ]]; then
    echo "Freeing port $port..."
    kill $pids 2>/dev/null || true
  fi
done

echo "Stopped."
