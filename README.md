# Org Master Cache

A cached microservice layer for NZQA organisation and contact master data, deployed on AWS with event-driven cache invalidation.

## Solution Overview

Org Master Cache sits between NZQA's internal consumers and the organisation/contact master data systems. It provides:

- **A REST API** for querying organisation details and managing contacts, secured with Azure AD JWT authentication
- **A Redis cache** (AWS ElastiCache) for low-latency reads of frequently accessed master data
- **An event-driven cache refresh** pipeline where an AWS Lambda listens to an SQS queue for data-change events and updates the cache accordingly

```
                          ┌───────────────────────┐
                          │     API Consumers      │
                          │  (internal services)   │
                          └───────────┬───────────┘
                                      │ HTTPS / JWT
                                      ▼
                          ┌───────────────────────┐
                          │    ALB (internal)      │
                          │       :443             │
                          └───────────┬───────────┘
                                      │
                          ┌───────────▼───────────┐
                          │   ECS Fargate Service  │
                          │   (Spring Boot 4.0)    │
                          │     ┌─────────────┐    │
                          │     │ Controllers │    │
                          │     │ /organizations│   │
                          │     │ /contacts     │   │
                          │     │ /api/ping     │   │
                          │     └──────┬──────┘    │
                          └────────────┼───────────┘
                                       │
                          ┌────────────▼───────────┐
                          │   ElastiCache (Redis)   │
                          └────────────▲───────────┘
                                       │
              ┌────────────────────────┘
              │ cache update
    ┌─────────▼──────────┐     ┌──────────────────┐
    │   Lambda Function   │◀────│    SQS Queue      │
    │ (CachingQueue       │     │ (data change      │
    │  EventHandler)      │     │  events)          │
    └────────────────────┘     └──────────────────┘
```

## Tech Stack

| Component         | Technology                                     |
|-------------------|------------------------------------------------|
| Language          | Java 21 (Amazon Corretto)                      |
| Framework         | Spring Boot 4.0.2                              |
| Build             | Gradle 8.14.3 (multi-module)                   |
| Cache Client      | Lettuce 6.4.2                                  |
| Security          | Spring Security OAuth2 + Azure AD JWT          |
| API Documentation | SpringDoc OpenAPI / Swagger UI                 |
| Domain Models     | OpenAPI Generator (from shared JSON schemas)   |
| Infrastructure    | AWS ECS Fargate, ALB, ElastiCache, Lambda, SQS |
| IaC               | CloudFormation                                 |
| CI/CD             | AWS CodeBuild → ECR → CloudFormation           |
| Container         | Docker (Corretto 21 Alpine)                    |

## Project Structure

```
org-master-cache/
├── application/               # Spring Boot app — controllers, config, security
├── core/                      # Business logic and Redis integration
├── clientapi/                 # API response DTOs
├── canonical-models-client/   # OpenAPI-generated domain model classes
├── lambda-caching-listener/   # AWS Lambda SQS consumer for cache updates
├── shared-schemas/            # Git submodule — canonical JSON Schema definitions
├── docs/                      # Documentation
├── openspec/                  # OpenSpec workflow artifacts
├── versioning/                # Build version scripts (Python)
├── template.yml               # CloudFormation stack (~555 lines)
├── buildspec.yml              # CodeBuild pipeline
├── Dockerfile                 # Container definition
└── build.gradle               # Root Gradle config (Java 21, JUnit 5)
```

### Module Dependencies

```
application ──▶ core ──▶ canonical-models-client ──▶ shared-schemas
     │                                                   (submodule)
     ├──▶ clientapi
     └──▶ canonical-models-client

lambda-caching-listener  (standalone — deployed as Lambda)
```

## API Endpoints

| Method | Path              | Auth Required | Description                          |
|--------|-------------------|---------------|--------------------------------------|
| GET    | `/organizations`  | Yes (JWT)     | Get organisation details by ID       |
| POST   | `/contacts`       | Yes (JWT)     | Create a new contact relationship    |
| GET    | `/api/ping`       | Yes (JWT)     | Service liveness / Redis connectivity|
| GET    | `/actuator/health`| No            | Health check (Spring Actuator)       |
| GET    | `/swagger-ui.html`| No            | Interactive API documentation        |
| GET    | `/api-docs`       | No            | OpenAPI spec (JSON/YAML)             |

## Prerequisites

- **Java 21** (Amazon Corretto recommended)
- **Gradle 8.14+** (or use the included `./gradlew` wrapper)
- **Redis** running locally for development (default: `localhost:6379`)
- **Azure AD** credentials configured for JWT validation (see `docs/AZURE_APP_PROTECTION_SETUP.md`)

## Getting Started

### Build

```bash
./gradlew clean build
```

### Run Locally

```bash
# Start Redis (e.g. via Docker)
docker run -d --name redis -p 6379:6379 redis:alpine

# Run with dev profile
AZURE_ISSUER_URI=https://your-issuer AZURE_APP_ID_URI=api://your-app-id \
  ./gradlew :application:bootRun --args='--spring.profiles.active=dev'
```

The service starts on port **8080**. Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

### Run Tests

```bash
./gradlew test
```

### Build Docker Image

```bash
./gradlew bootJar
cd application && mkdir -p build/dependency && cd build/dependency && jar -xf ../libs/*.jar && cd ../../..
docker build -t org-master-cache .
```

## Environments

| Environment | Purpose                |
|-------------|------------------------|
| `dev`       | Development            |
| `test01`    | Integration testing    |
| `pp2`       | Pre-production         |
| `prod`      | Production (24/7 SLA)  |

Infrastructure is provisioned via CloudFormation (`template.yml`). Each environment has its own AWS certificates, Azure AD app registrations, and scaling parameters.

## Documentation

- [Azure AD App Protection Setup](docs/AZURE_APP_PROTECTION_SETUP.md)
- [OpenAPI / Swagger Setup](docs/OPENAPI_SWAGGER_SETUP.md)

## Current Status

This project is in **skeleton/scaffold state**. The infrastructure, module structure, security configuration, and API scaffolding are in place. Controllers return stub responses and the Lambda handler has placeholder logic. Implementation of actual caching logic, data retrieval, and business rules is pending.
