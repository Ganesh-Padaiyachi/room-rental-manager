#!/bin/bash
# Show whether backend/frontend are running
ROOT="$(cd "$(dirname "$0")" && pwd)"
PID_DIR="$ROOT/.run"

check() {
  local name="$1"
  local file="$2"
  local port="$3"
  if [[ -f "$file" ]] && kill -0 "$(cat "$file")" 2>/dev/null; then
    echo "$name: running (PID $(cat "$file"), port $port)"
  elif lsof -ti tcp:"$port" >/dev/null 2>&1; then
    echo "$name: running on port $port (not started via start.sh)"
  else
    echo "$name: stopped"
  fi
}

check "Backend " "$PID_DIR/backend.pid" 8080
check "Frontend" "$PID_DIR/frontend.pid" 5173
