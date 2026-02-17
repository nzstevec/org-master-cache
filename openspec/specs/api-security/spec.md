# API Security

## Overview

All API endpoints are secured using OAuth2 JWT bearer tokens issued by Azure Active Directory. The service operates as a stateless resource server — no server-side sessions are maintained.

## Requirements

### Authentication

- The service MUST validate incoming JWTs against the Azure AD OIDC issuer URI.
- The service MUST verify that the JWT `aud` (audience) claim matches the configured Azure App ID URI.
- The service MUST reject requests with missing, expired, or invalid tokens with HTTP 401.
- The service MUST NOT maintain server-side sessions (stateless session policy).
- CSRF protection is disabled (appropriate for stateless JWT APIs).

### Public Endpoints

The following endpoints MUST be accessible without authentication:

| Path                | Purpose                        |
|---------------------|--------------------------------|
| `/actuator/health`  | Health check (load balancer)   |
| `/swagger-ui.html`  | Swagger UI entry point         |
| `/swagger-ui/**`    | Swagger UI static assets       |
| `/api-docs/**`      | OpenAPI specification           |
| `/api-docs.yaml`    | OpenAPI specification (YAML)   |

### Protected Endpoints

All other endpoints (`/**`) MUST require a valid authenticated JWT bearer token.

## Configuration

| Property                                         | Source            | Description                        |
|--------------------------------------------------|-------------------|------------------------------------|
| `spring.security.oauth2.resourceserver.jwt.issuer-uri` | `AZURE_ISSUER_URI` env var | Azure AD OIDC issuer endpoint |
| `spring.security.oauth2.resourceserver.jwt.audiences`  | `AZURE_APP_ID_URI` env var | Expected audience claim value |

## Current State

- Security filter chain is fully configured.
- JWT validation is wired via Spring Boot auto-configuration.
- Per-environment Azure AD settings are managed in CloudFormation (`template.yml` mappings).
