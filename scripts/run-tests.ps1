<#
Run backend tests on Windows PowerShell.
If Maven is installed, runs `mvn test`. Otherwise, falls back to running Maven inside a Docker container.
#>
try {
  if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Write-Output "Found mvn on PATH — running 'mvn test'..."
    mvn test
    exit $LASTEXITCODE
  }
} catch { }

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
  Write-Error "Neither 'mvn' nor 'docker' are available on PATH. Install Maven or Docker to run tests locally."
  exit 1
}

Write-Output "Maven not found, using Docker image 'maven:3.9.4-eclipse-temurin-17' to run tests..."
docker run --rm -v "${PWD}:/usr/src/app" -w /usr/src/app maven:3.9.4-eclipse-temurin-17 mvn test
