#!/bin/bash
# Stops are not handled — stop Spring Boot first, then run: ./reset-db.sh
DIR="$(cd "$(dirname "$0")" && pwd)"
rm -rf "$DIR/data"
echo "Deleted $DIR/data — start the app again for a fresh database."
