Fraud Rule Engine — Monorepo Guide

Overview
- This repository contains a Maven multi-module project with both example modules (api, processor, transaction-categorization) and a production-style microservices suite now located at the repository root.
- Microservices (root-level modules):
  - ingestion-api (HTTP endpoint to submit transactions → publishes to RabbitMQ)
  - rule-engine-worker (consumes from RabbitMQ, evaluates rules, persists results)
  - retrieval-api (HTTP endpoint to fetch fraud check results from MongoDB)
  - Infrastructure (via Docker Compose): PostgreSQL (rules), MongoDB (results), RabbitMQ (messaging)

Repository layout (high level)
- pom.xml                         → Root Maven aggregator
- fre-models/                     → Shared models for microservices (Transaction, FraudCheckResult)
- ingestion-api/                  → HTTP API to submit transactions
- rule-engine-worker/             → Worker that processes messages
- retrieval-api/                  → HTTP API to read results
- docker-compose.yml              → Full stack (infra + services) for end-to-end run at the root
- docker-compose.infra.yml        → Infra-only compose (PostgreSQL + RabbitMQ) for local dev
- architecture_and_design.txt     → Architecture and design overview (junior‑friendly)

Prerequisites
- Java 17 (e.g., Eclipse Temurin 17)
- Maven 3.9+ (mvn -v should show Java 17)
- Git
- Docker Desktop with Docker Compose (on Windows, run your terminal as Administrator when using Docker)
- Optional tools for testing APIs:
  - curl (macOS/Linux) or Invoke-RestMethod (Windows PowerShell)
  - Postman or HTTPie

Before you start — pre-flight checks
- Verify Java and Maven:
  - mvn -v  → should show Java 17
  - echo $env:JAVA_HOME (PowerShell) or echo $JAVA_HOME (bash) → points to JDK 17
- Verify Docker Desktop is running and the CLI works:
  - docker --version
  - docker compose version (or docker-compose --version)
- Windows tip: Use an elevated (Administrator) PowerShell when running Docker/Compose. Maven and API calls do not require Administrator.

Quick start (build and test the repository)
1) Clone and open a terminal at the repository root:
   - Windows PowerShell: cd C:\fraud-rule-engine
   - macOS/Linux: cd /path/to/fraud-rule-engine

2) Build everything and run tests:
   mvn clean verify

   We verified this command completes successfully in this repository (all tests pass).

Where to run commands (quick guide)
- Repository root (C:\fraud-rule-engine): mvn clean verify, build microservice JARs, run the full-stack compose via docker-compose.yml, or start infra-only via docker-compose.infra.yml.

Running the full microservices suite (root)
You can run the complete system (databases, broker, and services) using the Compose file at the repository root.

Step A — Build service JARs for Docker images
The microservice Dockerfiles copy a pre-built JAR from each module's target directory. Build them first:
  mvn -DskipTests package

This produces the necessary target/*.jar files for ingestion-api, rule-engine-worker, and retrieval-api.

Step B — Start the stack with Docker Compose (run PowerShell/Terminal as Administrator for Docker):
  docker compose -f docker-compose.yml up -d --build

Notes:
- If your Docker uses docker-compose instead of docker compose, replace the command accordingly: docker-compose -f docker-compose.yml up -d --build
- On Windows, open PowerShell/Terminal as Administrator before running Docker commands.

Swagger/OpenAPI UIs
- Ingestion API Swagger UI: http://localhost:8000/swagger-ui.html (or /swagger-ui/index.html)
- Retrieval API Swagger UI: http://localhost:8002/swagger-ui.html (or /swagger-ui/index.html)

Test using Swagger UI (POST then GET)
1) Open the Ingestion API Swagger UI at http://localhost:8000/swagger-ui.html
   - Expand POST /v1/check → Try it out → paste this example JSON and Execute:
     {
       "transactionId": "tx-123",
       "userId": "user-42",
       "amount": 120.5,
       "currency": "USD",
       "timestamp": "2025-01-01T12:00:00Z",
       "location": { "countryCode": "US" }
     }
   - You should receive HTTP 202 with a JSON body containing a checkId and status PENDING.

2) Open the Retrieval API Swagger UI at http://localhost:8002/swagger-ui.html
   - Expand GET /v1/results/{checkId} → Try it out → paste the checkId from step 1 → Execute.
   - If the worker has completed processing, you will receive HTTP 200 with a FraudCheckResult. If not ready yet, it may return 404; wait a second and try again.

Legacy note
- Prior legacy and sample modules have been removed to simplify the project. Use the root modules and docker-compose.yml.

Troubleshooting — HTTP 503 from /v1/check
- If POST /v1/check returns 503 Service Unavailable, the ingestion-api couldn’t publish the message to RabbitMQ (broker down or wrong credentials).
- For the full stack at the root (docker-compose.yml), RabbitMQ credentials are guest/guest and are injected via environment variables. Ensure the RabbitMQ container is up and healthy. RabbitMQ UI: http://localhost:15672 (guest/guest).
- For the infra-only compose at the repo root (docker-compose.infra.yml), RabbitMQ credentials are user/password. When running ingestion-api locally (e.g., via mvn spring-boot:run), it defaults to user/password to match this setup. You can override via SPRING_RABBITMQ_* env vars.
- The ingestion-api returns 503 intentionally in these error cases to be explicit instead of a generic 500. Fix the broker/credentials and retry the request.

Credential and environment cheat‑sheet
- Full stack (docker-compose.yml at root):
  - RabbitMQ → host: rabbitmq (inside network), UI at http://localhost:15672, creds guest/guest
  - Services get creds via env vars (guest/guest) — no extra action required
- Infra-only (root docker-compose.infra.yml):
  - RabbitMQ UI at http://localhost:15672, creds user/password
  - If you run ingestion-api locally, defaults are user/password (matching infra-only). You can override locally via environment variables, e.g.:
    - Windows PowerShell: $env:SPRING_RABBITMQ_USERNAME="guest"; $env:SPRING_RABBITMQ_PASSWORD="guest"
    - macOS/Linux: export SPRING_RABBITMQ_USERNAME=guest; export SPRING_RABBITMQ_PASSWORD=guest

Services and default endpoints
- Ingestion API: http://localhost:8000
  - POST /v1/check
  - Swagger UI: /swagger-ui.html
- Retrieval API: http://localhost:8002
  - GET  /v1/results/{checkId}
  - Swagger UI: /swagger-ui.html
- RabbitMQ Management UI: http://localhost:15672
  - Credentials (full stack at root): guest / guest
  - Credentials (infra-only compose at repo root): user / password
- PostgreSQL (rules): localhost:5432 (compose-internal service: postgres)
- MongoDB (results): localhost:27017 (compose-internal service: mongo)

Example: submit a transaction (we ran this flow against the code in this repo)
Payload (matches fre-models/src/main/java/com/fre/Transaction.java):
{
  "transactionId": "tx-123",
  "userId": "user-42",
  "amount": 120.5,
  "currency": "USD",
  "timestamp": "2025-01-01T12:00:00Z",
  "location": { "countryCode": "US" }
}

Using curl (macOS/Linux):
  curl -X POST http://localhost:8000/v1/check \
       -H "Content-Type: application/json" \
       -d '{
             "transactionId":"tx-123",
             "userId":"user-42",
             "amount":120.5,
             "currency":"USD",
             "timestamp":"2025-01-01T12:00:00Z",
             "location":{"countryCode":"US"}
           }'

Using Windows PowerShell (Invoke-RestMethod):
  $body = @{ transactionId = "tx-123"; userId = "user-42"; amount = 120.5; currency = "USD"; timestamp = "2025-01-01T12:00:00Z"; location = @{ countryCode = "US" } } | ConvertTo-Json -Depth 6
  $resp = Invoke-RestMethod -Method Post -Uri "http://localhost:8000/v1/check" -ContentType "application/json" -Body $body
  $resp

Expected response from ingestion-api (HTTP 202 Accepted):
{
  "checkId": "chk_...",  
  "status": "PENDING",
  "links": { "result": "/v1/results/chk_..." }
}

Capture the checkId value for retrieval:
  # macOS/Linux (bash):
  CHECK_ID=$(curl -s -X POST http://localhost:8000/v1/check -H 'Content-Type: application/json' -d '{"transactionId":"tx-123","userId":"user-42","amount":120.5,"currency":"USD","timestamp":"2025-01-01T12:00:00Z","location":{"countryCode":"US"}}' | jq -r .checkId)
  echo $CHECK_ID

  # Windows PowerShell:
  $resp = Invoke-RestMethod -Method Post -Uri "http://localhost:8000/v1/check" -ContentType "application/json" -Body $body
  $CHECK_ID = $resp.checkId
  Write-Host $CHECK_ID

Retrieve the result (poll until available)
The worker processes the message asynchronously and persists to MongoDB. The retrieval API returns 200 OK with a FraudCheckResult when ready, or 404 if not found yet.

macOS/Linux (bash):
  for i in {1..20}; do
    http_code=$(curl -s -o /tmp/resp.json -w "%{http_code}" http://localhost:8002/v1/results/$CHECK_ID)
    if [ "$http_code" = "200" ]; then
      echo Result ready:
      cat /tmp/resp.json | jq .
      break
    fi
    echo "Not ready yet (HTTP $http_code). Retrying..."
    sleep 1
  done

Windows PowerShell:
  for ($i = 0; $i -lt 20; $i++) {
    try {
      $result = Invoke-RestMethod -Method Get -Uri "http://localhost:8002/v1/results/$CHECK_ID"
      Write-Host "Result ready:"; $result | ConvertTo-Json -Depth 6; break
    } catch {
      Write-Host "Not ready yet. Retrying..."; Start-Sleep -Seconds 1
    }
  }

Shut down the full stack
From the repository root:
  docker compose -f docker-compose.yml down

Alternative: start only infrastructure for local dev
At the repository root, there is an infra-only compose file that starts PostgreSQL and RabbitMQ (no services):
  docker compose -f docker-compose.infra.yml up -d

Use this if you want to run or test individual applications locally (e.g., start a Spring Boot app from your IDE) while reusing containerized infra. Credentials here are:
- PostgreSQL: user/password on DB fraud_detection (port 5432)
- RabbitMQ Management UI: http://localhost:15672 → user/password

Local development tips
- Java/Maven
  - Use Java 17 (JAVA_HOME pointing to JDK 17).
  - mvn -v should report Java 17.
  - mvn clean verify builds the root reactor (fre-models, ingestion-api, rule-engine-worker, retrieval-api). We verified this build is green.
- Docker/Desktop on Windows
  - Open PowerShell/Terminal as Administrator before running Docker/Compose.
  - If using WSL2 backend, ensure Docker Desktop is running and WSL integration is enabled.
- Ports already in use
  - If 5432/5672/15672/8000/8002 are in use, stop conflicting services or edit the compose files to free ports.
- Clean and rebuild images
  - docker compose down -v (removes volumes; beware of data loss)
  - docker compose build --no-cache
  - docker compose up -d

Troubleshooting quick checklist
- Are the containers up? → docker compose ps (run from C:\fraud-rule-engine)
- Any startup errors? → docker compose logs --no-color
- Are ports listening? → Test-NetConnection localhost -Port 15672/8000/8002 (PowerShell)
- RabbitMQ reachable? → open http://localhost:15672 in a browser and log in (guest/guest for full stack; user/password for infra-only)
- 503 from /v1/check? → RabbitMQ down or wrong credentials; see “Troubleshooting — HTTP 503” above.
- Script won’t run on Windows? → use -ExecutionPolicy Bypass or set execution policy for CurrentUser.

Frequently asked questions
- Q: The Docker build fails because no JAR is found in target/.
  - A: Ensure you ran mvn -DskipTests package first. The Dockerfiles copy target/*.jar into the image.
- Q: I can’t connect to Docker on Windows (permission or pipe errors).
  - A: Start Docker Desktop, then open PowerShell as Administrator and retry. Restart Docker Desktop if needed.
- Q: Tests fail or use a different Java version.
  - A: Ensure JAVA_HOME points to JDK 17 and mvn -v shows Java 17. Clean with mvn clean and retry.

License
This repository does not declare a license. Consult your organization’s policies before distribution.
