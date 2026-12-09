#!/bin/bash

set -e

echo "=== Bridge360 Hiring Service ==="

# Check Java version
echo "Checking Java version..."
JAVA_VERSION=$(java -version 2>&1 | head -n 1)
echo "Java: $JAVA_VERSION"

if ! java -version &> /dev/null; then
    echo "Error: Java is not installed or not in PATH"
    exit 1
fi

# Build with Maven
echo "Building with Maven..."
mvn clean package -DskipTests -q

# Run the JAR
echo "Starting application..."
java -jar target/*-shaded.jar
