#!/bin/bash

set -e

echo "=== Resetting Bridge360 Database ==="

DATA_DIR="./data"

# Check if data directory exists
if [ -d "$DATA_DIR" ]; then
    echo "Deleting data directory: $DATA_DIR"
    rm -rf "$DATA_DIR"
    echo "Data directory deleted."
else
    echo "Data directory does not exist. Nothing to delete."
fi

echo ""
echo "Starting server with fresh database..."
java -jar target/*-shaded.jar &
SERVER_PID=$!

echo "Server started with PID: $SERVER_PID"
echo "Database has been reset. The server will start with empty data."
echo "Press Ctrl+C to stop the server."

# Wait for the server process
wait $SERVER_PID
