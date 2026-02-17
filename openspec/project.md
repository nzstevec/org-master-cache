# Org Master Cache — Project Context

## Overview

Org Master Cache is an NZQA (New Zealand Qualifications Authority) microservice that provides a cached read/write layer over organisation and contact master data. It exposes a REST API secured with Azure AD JWT tokens, backed by a Redis cache (AWS ElastiCache), and includes an AWS Lambda listener that processes cache-invalidation events from an SQS queue.

The project is currently in **skeleton state** — the infrastructure, module boundaries, security, and API scaffolding are in place, but the controllers return stub responses and the Lambda handler has TODO placeholders.

## Tech Stack

| Layer              | Technology                                          |
|--------------------|-----------------------------------------------------|
| Language           | Java 21 (Amazon Corretto)                           |
| Framework          | Spring Boot 4.0.2                                   |
| Build              | Gradle 8.14.3 (wrapper), multi-module               |
| Cache              | Redis via Lettuce 6.4.2                             |
| Security           | Spring Security OAuth2 Resource Server (Azure AD JWT) |
| API Docs           | SpringDoc OpenAPI (springdoc-openapi-starter-webmvc-ui 2.8.6) |
| Code Generation    | OpenAPI Generator 7.13.0 (canonical domain models)  |
| Testing            | JUnit 5 (Jupiter 5.10.2), Spring Boot Test           |
| Container          | Docker (Amazon Corretto 21 Alpine base)              |
| Cloud              | AWS — ECS Fargate, ALB, ElastiCache Redis, Lambda, SQS, CloudWatch |
| CI/CD              | AWS CodeBuild (buildspec.yml) → ECR → CloudFormation |
| IaC                | CloudFormation (template.yml, ~555 lines)            |
| Identity           | Azure AD (OIDC/JWT issuer via `sts.windows.net`)     |
| Versioning         | Python script (`versioning/readversion.py`)          |

## Directory Structure

```
org-master-cache/
├── application/              # Spring Boot application module (entry point)
│   ├── build.gradle          # Spring Boot plugin, web/security/actuator/OpenAPI deps
│   └── src/main/java/.../application/
│       ├── OrgMasterCacheApplication.java   # @SpringBootApplication entry point
│       ├── ApplicationConfig.java           # Bean wiring (PingService, Redis config)
│       ├── SecurityConfig.java              # OAuth2 JWT resource server, stateless sessions
│       └── web/
│           ├── ContactController.java       # POST /contacts (stub)
│           ├── OrganizationController.java  # GET /organizations (stub)
│           └── PingController.java          # GET /api/ping (health/liveness)
│
├── core/                     # Business logic module
│   ├── build.gradle          # java-library, Lettuce Redis client
│   └── src/main/java/.../core/
│       └── PingService.java  # Redis connectivity check (Lettuce)
│
├── clientapi/                # API response models (shared DTOs)
│   ├── build.gradle          # java-library, no external deps
│   └── src/main/java/.../clientapi/
│       └── PingResponse.java # Java record for ping response
│
├── canonical-models-client/  # OpenAPI-generated domain models
│   ├── build.gradle          # OpenAPI Generator plugin config
│   ├── canonical-models.openapi.yaml  # References shared-schemas
│   └── src/main/java/.../canonicalmodels/model/
│       ├── Organisation.java, OrganisationAddress.java, ...
│       ├── Person.java, PersonRelationship.java, ...
│       ├── Provider.java, School.java, TertiaryProvider.java, ...
│       └── AddContactInput.java, COPApproval.java, ...
│
├── lambda-caching-listener/  # Standalone AWS Lambda (SQS consumer)
│   ├── build.gradle          # java-library, packages as lambda-caching-listener.jar
│   └── src/main/java/.../lambda/
│       └── CachingQueueEventHandler.java  # SQS event handler (stub)
│
├── shared-schemas/           # Git submodule — canonical JSON schemas
├── openspec/                 # OpenSpec workflow artifacts
├── docs/                     # Project documentation
├── versioning/               # Build version management (Python)
├── template.yml              # CloudFormation IaC (ECS, ALB, Redis, Lambda, SQS)
├── buildspec.yml             # AWS CodeBuild pipeline definition
├── Dockerfile                # Container image (Corretto 21 Alpine)
├── env-configuration.json    # Environment config (currently empty)
└── build.gradle / settings.gradle  # Root Gradle config
```

## Architectural Patterns

### Multi-Module Gradle Project
The codebase follows a **layered module** architecture with clear dependency direction:
- `application` → `core`, `clientapi`, `canonical-models-client`
- `core` → `canonical-models-client`
- `clientapi` → (standalone, no project deps)
- `lambda-caching-listener` → (standalone, no project deps)
- `canonical-models-client` → `shared-schemas` (build-time codegen input)

### Hexagonal-ish Separation
- **application**: Inbound adapters (controllers, Spring config, security)
- **core**: Domain/business logic (currently just PingService)
- **clientapi**: Outbound API contracts (response DTOs)
- **canonical-models-client**: Domain model contracts (generated from shared schema)

### Security Model
- Stateless JWT-based authentication (no sessions)
- Azure AD as the identity provider (OIDC issuer)
- Public endpoints: `/actuator/health`, `/swagger-ui/**`, `/api-docs/**`
- All other endpoints require authenticated JWT bearer token

### Infrastructure Pattern (CQRS-like)
- **Read path**: ECS Fargate service → REST API → Redis cache
- **Write/invalidation path**: SQS queue → Lambda function → Redis cache update
- This separates the API-serving concern from cache population, enabling event-driven cache refresh

### API-First Domain Models
- Canonical models are defined in JSON Schema (`shared-schemas/` submodule)
- OpenAPI Generator produces Java POJOs from these schemas at build time
- Multiple services can share the same schema definitions via the git submodule

### Deployment Topology
- **4 environments**: dev, test01, pp2 (pre-prod), prod
- ECS Fargate with ALB (internal scheme, HTTPS/443)
- ElastiCache Redis (single node, t2.small/t2.medium for prod)
- Auto-scaling based on custom response-time CloudWatch metrics
- Lambda triggered by SQS event source mapping (batch size 10)

## Conventions

- **Package root**: `nz.govt.nzqa.orgmastercache`
- **Team tag**: `cxip`
- **Product tag**: `org-master-cache`
- **Port**: 8080 (container), 443 (load balancer)
- **Health check**: `/actuator/health` (Spring Actuator)
- **API docs**: `/swagger-ui.html`, `/api-docs`
