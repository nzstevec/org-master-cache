# Contact API

## Overview

The Contact API allows consumers to create new contact (person-to-organisation) relationships. A contact represents a `PersonRelationship` linking a person to an organisation.

## Requirements

### POST /contacts

- The endpoint MUST accept an `AddContactInput` JSON request body.
- The endpoint MUST create a new contact relationship and return the created `PersonRelationship`.
- The endpoint MUST assign a unique `personRelationshipMasterID` to the created relationship.
- The endpoint MUST require a valid JWT bearer token.
- The endpoint MUST return HTTP 400 for invalid or missing request body fields.
- The endpoint SHOULD persist the contact relationship (cache and/or upstream system).

### Request Model — `AddContactInput`

Defined in the canonical models (generated from shared schemas). Contains the input fields necessary to establish a person-organisation contact relationship.

### Response Model — `PersonRelationship`

| Field                        | Type   | Description                         |
|------------------------------|--------|-------------------------------------|
| `personRelationshipMasterID` | String | Unique identifier for the relationship |

_(Full schema defined in `shared-schemas/` canonical models.)_

## Current State

- Controller exists at `application/.../web/ContactController.java`.
- **Stub implementation**: generates a random UUID as `personRelationshipMasterID`, ignores input fields.
- No validation, no persistence, no upstream system integration.
