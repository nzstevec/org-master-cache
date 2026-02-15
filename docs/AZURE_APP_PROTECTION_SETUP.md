# Azure App Protection Setup

This document describes how to configure this service as an Azure-protected resource server using JWT validation.

## 1. Configure per-environment Azure values in `template.yml`

Add mappings for:
- `AzureAppIdMap`: API audience (`app-id-uri`)
- `AzureIssuerUriMap`: token issuer URI (`issuer-uri`)

Example:

```yaml
Mappings:
  AzureAppIdMap:
    dev:
      Value: "api://org-master-cache-dev"
    test01:
      Value: "api://org-master-cache-test01"
    pp2:
      Value: "api://org-master-cache-pp2"
    prod:
      Value: "api://org-master-cache-prod"

  AzureIssuerUriMap:
    dev:
      Value: "https://login.microsoftonline.com/<dev-tenant-id>/v2.0"
    test01:
      Value: "https://login.microsoftonline.com/<test01-tenant-id>/v2.0"
    pp2:
      Value: "https://login.microsoftonline.com/<pp2-tenant-id>/v2.0"
    prod:
      Value: "https://login.microsoftonline.com/<prod-tenant-id>/v2.0"
```

Then inject both values into ECS task container environment:

```yaml
Environment:
  - Name: AZURE_APP_ID_URI
    Value: !FindInMap [ AzureAppIdMap, !Ref Env, Value ]
  - Name: AZURE_ISSUER_URI
    Value: !FindInMap [ AzureIssuerUriMap, !Ref Env, Value ]
```

Notes:
- Replace placeholder tenant IDs with real values.
- Prefer `.../v2.0` issuer format when validating AAD v2 tokens.

## 2. Add Spring Security dependencies

In `application/build.gradle`:

```gradle
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'org.springframework.boot:spring-boot-starter-oauth2-resource-server'
```

## 3. Configure JWT validation in `application.yml`

In `application/src/main/resources/application.yml`:

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${AZURE_ISSUER_URI}
          audiences: ${AZURE_APP_ID_URI}
```

## 4. Add Spring Security filter chain

Create `application/src/main/java/nz/govt/nzqa/orgmastercache/application/SecurityConfig.java`:

- Enable stateless API security.
- Require authentication for all business endpoints.
- Exclude Swagger endpoints from security.
- Keep `/actuator/health` public for ALB health checks.

Allowed (unauthenticated) endpoints:
- `/actuator/health`
- `/swagger-ui.html`
- `/swagger-ui/**`
- `/api-docs/**`
- `/api-docs.yaml`

All other endpoints should be authenticated via bearer JWT.

## 5. Validate locally

Compile:

```bash
./gradlew :application:compileJava
```

Optional runtime checks:
- `GET /actuator/health` should return 200 without token.
- `GET /swagger-ui.html` should load without token.
- Protected API endpoint (for example `/api/ping`) should return 401 without token and 200 with valid Azure JWT.

## 6. Common pitfalls

- Wrong issuer format:
  - Ensure issuer in token exactly matches `AZURE_ISSUER_URI`.
- Wrong audience:
  - Ensure token `aud` claim matches `AZURE_APP_ID_URI`.
- Missing env vars in ECS task:
  - Confirm `AZURE_APP_ID_URI` and `AZURE_ISSUER_URI` are present in container definition.
