#!/bin/bash
# Start Paying Guests Manager (backend + frontend)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
PID_DIR="$ROOT/.run"
BACKEND_PID="$PID_DIR/backend.pid"
FRONTEND_PID="$PID_DIR/frontend.pid"
BACKEND_LOG="$PID_DIR/backend.log"
FRONTEND_LOG="$PID_DIR/frontend.log"

mkdir -p "$PID_DIR"

if [[ -f "$BACKEND_PID" ]] && kill -0 "$(cat "$BACKEND_PID")" 2>/dev/null; then
  echo "Backend already running (PID $(cat "$BACKEND_PID"))."
else
  echo "Starting backend on http://localhost:8080 ..."
  (
    cd "$ROOT/backend"
    nohup mvn -q spring-boot:run >"$BACKEND_LOG" 2>&1 &
    echo $! >"$BACKEND_PID"
  )
fi

if [[ -f "$FRONTEND_PID" ]] && kill -0 "$(cat "$FRONTEND_PID")" 2>/dev/null; then
  echo "Frontend already running (PID $(cat "$FRONTEND_PID"))."
else
  if [[ ! -d "$ROOT/frontend/node_modules" ]]; then
    echo "Installing frontend dependencies (first time only)..."
    (cd "$ROOT/frontend" && npm install)
  fi
  echo "Starting frontend on http://localhost:5173 ..."
  (
    cd "$ROOT/frontend"
    nohup npm run dev >"$FRONTEND_LOG" 2>&1 &
    echo $! >"$FRONTEND_PID"
  )
fi

echo ""
echo "App starting up."
LAN_IP="$(ipconfig getifaddr en0 2>/dev/null || ipconfig getifaddr en1 2>/dev/null || true)"
if [[ -n "$LAN_IP" ]]; then
  echo "  Mac:    http://localhost:5173"
  echo "  Phone:  http://${LAN_IP}:5173  (same Wi‑Fi)"
else
  echo "  Open:   http://localhost:5173"
  echo "  Phone:  run 'ipconfig getifaddr en0' for your Mac's Wi‑Fi IP"
fi
echo "Logs:  $BACKEND_LOG"
echo "       $FRONTEND_LOG"
echo "Stop:  $ROOT/stop.sh"
