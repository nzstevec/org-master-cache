# Organization API

## Overview

The Organization API provides read access to organisation master data. Consumers query organisation details by ID through a REST endpoint, with data served from the Redis cache.

## Requirements

### GET /organizations

- The endpoint MUST accept an `organizationId` query parameter identifying the organisation to retrieve.
- The endpoint MUST return organisation details as a JSON response using the canonical `Organisation` model.
- The endpoint MUST require a valid JWT bearer token.
- The endpoint SHOULD return data from the Redis cache when available.
- The endpoint MUST return HTTP 404 when the requested organisation is not found.
- The endpoint MUST return HTTP 400 for missing or malformed `organizationId` parameter.

### Response Model

The `Organisation` canonical model includes:

| Field                     | Type   | Description                      |
|---------------------------|--------|----------------------------------|
| `organisationMasterID`    | String | Unique master identifier         |
| `country`                 | String | Country of the organisation      |
| `organisationNames`       | List   | Associated organisation names    |
| `organisationAddresses`   | List   | Associated addresses             |
| `organisationIdentifiers` | List   | External identifiers             |
| `organisationRoles`       | List   | Roles held by the organisation   |
| `organisationRelationships` | List | Relationships to other entities  |

_(Full schema defined in `shared-schemas/` canonical models.)_

## Current State

- Controller exists at `application/.../web/OrganizationController.java`.
- **Stub implementation**: returns a hard-coded `Organisation` with the provided ID and "New Zealand" country.
- No Redis integration, no real data retrieval, no error handling.
