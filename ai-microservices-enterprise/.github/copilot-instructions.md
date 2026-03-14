# GitHub Copilot Workspace Instructions
# AI Microservices Enterprise Platform
# Author: Rashul Rajput — Chandigarh University

## Project Overview
This is a Java Spring Boot microservices platform for deploying AI/ML models in enterprise systems.
It is the code implementation of the research paper:
"Implementation of AI Models within Enterprise Systems using Microservices Architecture with Java Spring Boot and Maven"

## Repository
- GitHub: https://github.com/RashulRajput/ai-microservices-enterprise
- Owner: RashulRajput

## How to push this project to GitHub using Copilot in VS Code

### Step 1 — Open in VS Code
Open the unzipped `ai-microservices-enterprise` folder in VS Code.

### Step 2 — Open Copilot Chat (Ctrl+Shift+I)
Ask Copilot:
> "Push this project to https://github.com/RashulRajput/ai-microservices-enterprise"

Or run these terminal commands directly:

```bash
git remote set-url origin https://YOUR_PAT@github.com/RashulRajput/ai-microservices-enterprise.git
git branch -m master main
git push -u origin main
```

Replace YOUR_PAT with a classic token (ghp_...) from:
https://github.com/settings/tokens/new
Select: repo scope → Generate token

### Step 3 — Verify
Visit: https://github.com/RashulRajput/ai-microservices-enterprise

## Module Structure
- api-gateway/              — Spring Cloud Gateway (port 8080)
- recommendation-service/   — DJL AI + Redis (port 8081)
- fraud-detection-service/  — DJL + Kafka (port 8082)
- product-catalog-service/  — MongoDB (port 8083)
- search-service/           — Elasticsearch (port 8084)
- inventory-service/        — PostgreSQL (port 8085)

## Run locally
```bash
mvn clean package -DskipTests
docker compose up --build -d
```

## Key files
- pom.xml              — Parent Maven BOM
- docker-compose.yml   — Full local stack
- k8s/manifests.yml    — Kubernetes deployment
- Jenkinsfile          — CI/CD pipeline
- .github/workflows/   — GitHub Actions
- README.md            — Full documentation
