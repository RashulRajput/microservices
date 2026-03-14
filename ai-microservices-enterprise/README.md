# AI Microservices Enterprise Platform

> **Implementation of Artificial Intelligence Models within Enterprise Systems using Microservices Architecture with Java Spring Boot and Maven**

**Authors:** Rashul Rajput

---

## Table of Contents

1. [Abstract](#abstract)
2. [Architecture Overview](#architecture-overview)
3. [Microservices](#microservices)
4. [Technology Stack](#technology-stack)
5. [Performance Results](#performance-results)
6. [Project Structure](#project-structure)
7. [Quick Start](#quick-start)
8. [Running with Docker Compose](#running-with-docker-compose)
9. [Kubernetes Deployment](#kubernetes-deployment)
10. [CI/CD Pipeline](#cicd-pipeline)
11. [API Reference](#api-reference)
12. [Security](#security)
13. [Observability](#observability)
14. [Development Guide](#development-guide)
15. [Research Background](#research-background)
16. [Citation](#citation)

---

## Abstract

This platform demonstrates deployment of AI/ML models into enterprise systems through a microservices architecture built on **Java Spring Boot** and **Maven**. It addresses scalability, maintainability, and compatibility challenges that traditional monolithic systems cannot efficiently handle for AI workloads.

Key outcomes from our experimental evaluation:

| Metric | Baseline (Monolith) | Optimised (Microservices) | Improvement |
|---|---|---|---|
| Average Response Time | 780 ms | 310 ms | **−60.3%** |
| Throughput (req/s) | 120 | 425 | **+254%** |
| Error Rate | 9.2% | 1.4% | **−84.8%** |
| CPU Utilisation | 87% | 58% | **−33.3%** |
| Memory Usage | 1.2 GB | 0.8 GB | **−33.3%** |

---

## Architecture Overview

```
                         ┌─────────────────────────────────────┐
  External Clients ──▶   │           API Gateway :8080          │
                         │  (JWT Auth · Rate Limiting · CB)     │
                         └──────────────┬──────────────────────┘
                                        │  lb://  (Eureka)
              ┌─────────────────────────┼──────────────────────────┐
              │                         │                           │
   ┌──────────▼──────────┐  ┌──────────▼──────────┐  ┌────────────▼──────┐
   │ Recommendation Svc  │  │ Fraud Detection Svc  │  │ Product Catalog   │
   │  :8081  DJL+Redis   │  │  :8082  DJL+Kafka    │  │  :8083  MongoDB   │
   └─────────────────────┘  └──────────────────────┘  └───────────────────┘
              │                         │
   ┌──────────▼──────────┐  ┌──────────▼──────────┐
   │    Search Service   │  │  Inventory Service   │
   │  :8084  Elasticsearch│  │  :8085  PostgreSQL   │
   └─────────────────────┘  └──────────────────────┘

   Infrastructure:  Redis · Kafka · MongoDB · PostgreSQL · Elasticsearch
   Observability:   Prometheus · Grafana
```

The architecture follows **domain-driven design (DDD)** principles — each service owns its domain, its data store, and its deployment lifecycle.

---

## Microservices

### API Gateway (`api-gateway` · port 8080)
Single entry point for all client traffic. Handles:
- **JWT/OAuth 2.0** authentication
- **Redis-backed rate limiting** — 10 req/s per user, burst of 20
- **Circuit breakers** via Resilience4j for every downstream route
- **Request logging** with per-request latency tracking
- Service discovery via **Spring Cloud Netflix Eureka**

### Recommendation Service (`recommendation-service` · port 8081)
AI-powered personalised product recommendations:
- **Deep Java Library (DJL)** for model inference (PyTorch/TensorFlow/MXNet)
- **Redis caching** — 68–72% cache hit rate reduces latency dramatically
- Async endpoint (`POST /recommendations/async`) for batch jobs
- Popularity-based fallback when inference fails (circuit breaker)
- Supports hot-swap of model versions without restart

### Fraud Detection Service (`fraud-detection-service` · port 8082)
Real-time transaction anomaly detection:
- Synchronous REST endpoint for on-demand scoring
- **Apache Kafka** consumer/producer for async ingestion (decouples scoring from ingestion)
- Multi-factor risk scoring: amount, geography, time-of-day, velocity
- Human-readable risk factor explanations for compliance
- Dead-letter topic for failed messages

### Product Catalog Service (`product-catalog-service` · port 8083)
Product information and metadata management:
- Full CRUD backed by **MongoDB**
- Stores 64-dimension product embeddings for similarity search
- Category filtering, keyword search

### Search Service (`search-service` · port 8084)
Full-text and semantic product search:
- **Elasticsearch** for inverted-index keyword search
- kNN vector search endpoint for semantic similarity
- Boosted fields: name×3, tags×2, description×1

### Inventory Service (`inventory-service` · port 8085)
Stock level and availability management:
- **PostgreSQL** via Spring Data JPA with HikariCP connection pooling
- Atomic stock reservation with optimistic locking
- Low-stock alerting endpoint
- Configurable reorder thresholds

---

## Technology Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2, Spring Cloud 2023 |
| Build | Maven 3.9 (parent POM with BOM management) |
| AI Inference | Deep Java Library (DJL) 0.25 — PyTorch engine |
| API Gateway | Spring Cloud Gateway (WebFlux/reactive) |
| Service Discovery | Spring Cloud Netflix Eureka |
| Caching | Redis 7.2 (Spring Cache abstraction) |
| Messaging | Apache Kafka 3.5 (Spring Kafka) |
| Databases | MongoDB 7, PostgreSQL 16, Elasticsearch 8.11 |
| Security | OAuth 2.0 · JWT · mTLS (service-to-service) |
| Resilience | Resilience4j (circuit breaker, retry, rate limiter) |
| Observability | Micrometer · Prometheus · Grafana |
| Containerisation | Docker · Kubernetes (HPA, Deployments, Services) |
| CI/CD | Jenkins (canary deploy) · GitHub Actions |
| JVM | Java 17, G1GC, container-aware heap sizing |

---

## Performance Results

### Optimisation Phases (Paper §5.3)

| Phase | Response Time | Throughput (req/s) | Error Rate | CPU |
|---|---|---|---|---|
| Baseline (monolith) | 780 ms | 120 | 9.2% | 87% |
| + Async Processing | 650 ms | 185 | 6.8% | 79% |
| + Redis Caching | 400 ms | 320 | 3.1% | 65% |
| **+ Kafka Messaging** | **310 ms** | **425** | **1.4%** | **58%** |
| **Total improvement** | **−60.3%** | **+254%** | **−84.8%** | **−33.3%** |

### Resource Efficiency

| Resource | Baseline | Optimised | Reduction |
|---|---|---|---|
| CPU Cores | 12 | 8 | 33.3% |
| Memory (GB) | 14.4 | 9.6 | 33.3% |
| Network I/O (Gbps) | 1.2 | 0.8 | 33.3% |
| Storage IOPs | 4500 | 3200 | 28.9% |
| Energy (kW) | 1.8 | 1.2 | 33.3% |

---

## Project Structure

```
ai-microservices-enterprise/
├── pom.xml                          # Parent POM (BOM, shared deps, plugins)
├── docker-compose.yml               # Full local stack
├── Dockerfile                       # Shared multi-stage build
├── Jenkinsfile                      # CI/CD pipeline with canary deploy
│
├── api-gateway/                     # Spring Cloud Gateway
│   └── src/main/java/.../gateway/
│       ├── ApiGatewayApplication.java
│       ├── config/GatewayRoutingConfig.java
│       ├── security/SecurityConfig.java
│       └── filter/RequestLoggingFilter.java
│
├── recommendation-service/          # DJL inference + Redis caching
│   └── src/main/java/.../recommendation/
│       ├── RecommendationServiceApplication.java
│       ├── controller/RecommendationController.java
│       ├── service/RecommendationService.java
│       ├── service/ModelLoadingService.java
│       └── model/Recommendation{Request,Response}.java
│
├── fraud-detection-service/         # Anomaly detection + Kafka
│   └── src/main/java/.../fraud/
│       ├── FraudDetectionApplication.java
│       ├── controller/FraudDetectionController.java
│       ├── service/FraudDetectionService.java
│       ├── kafka/TransactionConsumer.java
│       └── model/{Transaction,FraudAssessment}.java
│
├── product-catalog-service/         # MongoDB CRUD
├── search-service/                  # Elasticsearch
├── inventory-service/               # PostgreSQL + JPA
│
├── k8s/
│   └── manifests.yml                # Deployments, Services, HPAs, Secrets
│
├── monitoring/
│   └── prometheus.yml               # Scrape configs for all services
│
└── .github/
    └── workflows/ci.yml             # GitHub Actions CI pipeline
```

---

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker 24+ and Docker Compose v2

### Build all modules
```bash
git clone https://github.com/YOUR_USERNAME/ai-microservices-enterprise.git
cd ai-microservices-enterprise
mvn clean package -DskipTests
```

### Run unit tests
```bash
mvn test
```

---

## Running with Docker Compose

Start the complete stack (all 6 microservices + Redis, Kafka, MongoDB, PostgreSQL, Elasticsearch, Prometheus, Grafana):

```bash
docker compose up --build -d
```

Wait for all services to pass their health checks:
```bash
docker compose ps
```

Services will be available at:

| Service | URL |
|---|---|
| API Gateway | http://localhost:8080 |
| Recommendation | http://localhost:8081 |
| Fraud Detection | http://localhost:8082 |
| Product Catalog | http://localhost:8083 |
| Search | http://localhost:8084 |
| Inventory | http://localhost:8085 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin/admin) |

Stop all services:
```bash
docker compose down -v
```

---

## Kubernetes Deployment

```bash
# Create namespace and deploy all resources
kubectl apply -f k8s/manifests.yml

# Verify all pods are running
kubectl get pods -n ai-microservices

# Check HPA status
kubectl get hpa -n ai-microservices

# View logs for a specific service
kubectl logs -f deployment/recommendation-service -n ai-microservices
```

The Kubernetes setup mirrors the experimental environment from **Paper §5.1**: 6 worker nodes, 8 vCPUs and 32 GB RAM each, Istio 1.16 service mesh, Prometheus 2.40 monitoring.

---

## CI/CD Pipeline

### Jenkins (Production)
The `Jenkinsfile` implements the full pipeline from **Paper §4.3**:

1. **Checkout** — clone and extract git SHA for image tagging
2. **Build** — `mvn clean compile`
3. **Unit Tests** — with JaCoCo coverage gate (≥70%)
4. **Package** — fat JARs
5. **OWASP Dependency Check** — fail on CVSS ≥ 7
6. **SonarQube** — quality gate must pass
7. **Docker Build & Push** — all 6 images tagged with build number + SHA
8. **Deploy to Staging** — rolling update
9. **Integration Tests** — against staging environment
10. **Canary Deploy to Production** — 20% of traffic, 5-minute observation window, auto-rollback if error rate > 2%

### GitHub Actions
`.github/workflows/ci.yml` runs on every push and PR:
- Build + unit tests (with Redis service container)
- OWASP scan
- Docker build and push to GHCR (on `main` branch only, parallel matrix per service)

---

## API Reference

### Recommendation Service

```http
POST /api/v1/recommendations
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "userId": "user-001",
  "productId": "prod-001",
  "category": "electronics",
  "topK": 10
}
```

Response:
```json
{
  "userId": "user-001",
  "recommendations": [
    { "productId": "PROD-0042", "productName": "Product 42", "score": 0.94, "category": "electronics" }
  ],
  "modelVersion": "1.0.0",
  "inferenceTimeMs": 12,
  "servedFromCache": false,
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### Fraud Detection Service

```http
POST /api/v1/fraud/evaluate
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "transactionId": "tx-12345",
  "userId": "user-001",
  "merchantId": "MERCHANT-XYZ",
  "amount": 249.99,
  "currency": "USD",
  "latitude": 40.7128,
  "longitude": -74.0060,
  "timestamp": "2024-01-15T10:30:00Z",
  "isInternational": false
}
```

Response:
```json
{
  "transactionId": "tx-12345",
  "fraudScore": 0.12,
  "riskLevel": "LOW",
  "decision": "APPROVE",
  "riskFactors": ["No significant risk factors detected"],
  "inferenceTimeMs": 8,
  "modelVersion": "1.0.0",
  "assessedAt": "2024-01-15T10:30:00Z"
}
```

### Inventory Service

```http
GET  /api/v1/inventory/product/{productId}/available?qty=5
POST /api/v1/inventory/reserve
     { "productId": "PROD-001", "quantity": 3 }
GET  /api/v1/inventory/low-stock
```

---

## Security

The platform implements a **zero-trust security model** (Paper §5.5):

- **API Gateway layer** — OAuth 2.0 + JWT validation on all `/api/v1/**` routes
- **Service-to-service** — mutual TLS (mTLS) via Istio service mesh
- **Secrets management** — Kubernetes Secrets (replace with HashiCorp Vault in production)
- **Rate limiting** — Redis-backed per-user token bucket at the Gateway
- **Input validation** — Bean Validation on all request DTOs
- **Dependency scanning** — OWASP Dependency Check in every CI run (fail on CVSS ≥ 7)

### Environment Variables (never commit secrets)
```bash
POSTGRES_PASSWORD=<strong-password>
JWT_ISSUER_URI=https://your-auth-server/realms/enterprise
REDIS_PASSWORD=<redis-auth-password>
```

---

## Observability

All services expose:
- `/actuator/health` — liveness and readiness probes
- `/actuator/prometheus` — Prometheus metrics scrape endpoint
- `/actuator/info` — build and version info

Key metrics tracked:
- `recommendation.request` — inference latency histogram
- `fraud.evaluate` — fraud scoring latency
- `http_server_requests_seconds` — per-endpoint request rate and error rate
- JVM heap/GC metrics via Micrometer

**Grafana dashboards** available at `http://localhost:3000` (after running Docker Compose). Import the JVM Micrometer dashboard (ID: 4701) for out-of-the-box JVM visibility.

---

## Development Guide

### Adding a new microservice

1. Create a new Maven module under the parent POM
2. Add the module to the `<modules>` section in the root `pom.xml`
3. Extend from the parent POM and add required Spring Boot starters
4. Add a `Dockerfile` (copy the shared one)
5. Add a service block to `docker-compose.yml`
6. Add a `Deployment` + `Service` + `HPA` to `k8s/manifests.yml`
7. Add a scrape target to `monitoring/prometheus.yml`

### Swapping the AI model backend

The Recommendation and Fraud Detection services use **DJL's engine-agnostic API**. To switch from PyTorch to TensorFlow:

```xml
<!-- In pom.xml, replace: -->
<artifactId>pytorch-engine</artifactId>
<!-- With: -->
<artifactId>tensorflow-engine</artifactId>
```

No application code changes are required — DJL handles the rest.

### JVM Tuning (Paper §5.4)

All services use these JVM flags (set in `Dockerfile` ENV):
```
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:+UseContainerSupport
-XX:MaxRAMPercentage=75.0
```

For AI inference workloads, consider also:
```
-XX:+UseZGC               # Ultra-low pause GC (Java 21+)
-Xss512k                  # Reduce per-thread stack size
```

---

## Research Background

This codebase is the implementation artefact accompanying the research paper:

> **"Implementation of Artificial Intelligence Models within Enterprise Systems using Microservices Architecture with Java Spring Boot and Maven"**

**Problem statement:** 87% of AI projects fail to reach production, with scalability and integration issues as primary failure factors. Traditional monolithic Java enterprise systems cannot efficiently support the dynamic resource requirements of AI/ML workloads.

**Solution:** A microservices architecture that:
- Decomposes AI functionality into independently scalable services
- Leverages the existing Java/Spring ecosystem (no Python dependency)
- Uses DJL for engine-agnostic AI inference
- Applies phased optimisation (async → caching → messaging) for measurable gains

**Experimental setup (Paper §5.1):**
- Kubernetes cluster: 6 worker nodes × 8 vCPUs × 32 GB RAM
- Load testing: Apache JMeter 5.5 in distributed mode
- AI model: Logistic Regression (Iris dataset, 96% accuracy) — lightweight to isolate architectural overhead
- Monitoring: Prometheus 2.40 with 15-second scrape interval

---

## Citation

If you use this codebase or reference the accompanying paper in your work, please cite:

```bibtex
@article{rajput2026ai-microservices,
  title   = {Implementation of Artificial Intelligence Models within Enterprise
             Systems using Microservices Architecture with Java Spring Boot and Maven},
  author  = {Rajput, Rashul
  journal = {Journal of Open Source Software},
  year    = {2026},
  institution = {Department of Computer Science and Engineering,
                 Chandigarh University, Mohali, India}
}
```

---

## License

This project is released under the **MIT License** — see [LICENSE](LICENSE) for details.
