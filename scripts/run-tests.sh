#!/usr/bin/env bash
set -euo pipefail

if command -v mvn >/dev/null 2>&1; then
  echo "Found mvn on PATH — running 'mvn test'..."
  mvn test
  exit $?
fi

if ! command -v docker >/dev/null 2>&1; then
  echo "Neither 'mvn' nor 'docker' are available. Install Maven or Docker to run tests." >&2
  exit 1
fi

echo "Maven not found, using Docker image 'maven:3.9.4-eclipse-temurin-17' to run tests..."
docker run --rm -v "$(pwd)":/usr/src/app -w /usr/src/app maven:3.9.4-eclipse-temurin-17 mvn test
