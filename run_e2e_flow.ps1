# E2E E-Commerce Microservices Automation Runner Script

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host " 🚀 Scalable E-Commerce Platform - E2E API Flow Runner " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

$MAVEN_CMD = "D:\java\.tools\apache-maven-3.9.16\bin\mvn.cmd"

# Step 1: Ensure Infrastructure Containers are UP
Write-Host "`n[1/4] Checking Infrastructure Containers (PostgreSQL, Redis, Kafka)..." -ForegroundColor Yellow
docker compose up -d

# Step 2: Build all microservices
Write-Host "`n[2/4] Compiling and Building all 12 Microservice Modules..." -ForegroundColor Yellow
& $MAVEN_CMD clean test-compile -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Maven build failed. Aborting E2E flow test." -ForegroundColor Red
    exit 1
}

# Step 3: Run Full Unit & Integration Test Suites
Write-Host "`n[3/4] Running Full Microservice Test Suite across all 12 modules..." -ForegroundColor Yellow
& $MAVEN_CMD test

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n==========================================================" -ForegroundColor Green
    Write-Host " 🎉 ALL 12 MICROSERVICES TEST SUITES PASSED SUCCESSFULLY!" -ForegroundColor Green
    Write-Host "==========================================================" -ForegroundColor Green
} else {
    Write-Host "❌ Tests failed." -ForegroundColor Red
    exit 1
}
