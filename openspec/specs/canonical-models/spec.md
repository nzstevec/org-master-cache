# Canonical Domain Models

## Overview

The canonical domain models define the shared data structures for organisations, persons, providers, and related entities across NZQA systems. Models are defined as JSON Schemas in the `shared-schemas` git submodule and generated into Java classes using the OpenAPI Generator.

## Requirements

### Schema Source

- Canonical model schemas MUST be defined in the `shared-schemas/` git submodule.
- The `canonical-models.openapi.yaml` file references these schemas and drives code generation.
- Schema changes propagate to all consuming services via the shared submodule.

### Code Generation

- Java model classes MUST be generated from the canonical OpenAPI/JSON Schema definitions using the OpenAPI Generator Gradle plugin (v7.13.0).
- Generated classes MUST use Jakarta EE annotations (`useJakartaEe: true`).
- Generated classes MUST use `java.time` date types (`dateLibrary: java8`).
- OpenAPI nullable support is disabled (`openApiNullable: false`).
- Only model classes are generated (no API clients, no supporting files, no docs/tests).
- `Set` types are mapped to `List` (with `ArrayList` instantiation) for JSON serialization compatibility.
- Generated classes use Jackson annotations for serialization.

### Domain Entities

The canonical model includes the following entity types:

| Entity                   | Description                                |
|--------------------------|--------------------------------------------|
| `Organisation`           | An organisation with addresses, names, roles, identifiers |
| `OrganisationAddress`    | Physical/postal address of an organisation |
| `OrganisationIdentifier` | External identifier (e.g., NZBN)           |
| `OrganisationName`       | Name record for an organisation            |
| `OrganisationRelationship` | Relationship between organisations       |
| `OrganisationRole`       | Role an organisation holds                 |
| `Person`                 | A person entity                            |
| `PersonAddress`          | Address of a person                        |
| `PersonEmailAddress`     | Email address of a person                  |
| `PersonName`             | Name record for a person                   |
| `PersonPhoneNumber`      | Phone number of a person                   |
| `PersonRelationship`     | Relationship linking a person to an org    |
| `PersonRole`             | Role a person holds                        |
| `Provider`               | Education provider                         |
| `ProviderHeadOffice`     | Head office of a provider                  |
| `School`                 | School entity                              |
| `TertiaryProvider`       | Tertiary education provider                |
| `QAActivity`             | Quality assurance activity                 |
| `SFPArrangement`         | Sub-field partnership arrangement          |
| `COPApproval`            | Certificate of Proficiency approval        |
| `AddContactInput`        | Input DTO for creating a contact           |

## Current State

- Code generation is fully configured in `canonical-models-client/build.gradle`.
- All 22 model classes are generated and available for use.
- The `shared-schemas` submodule is referenced but its contents depend on the submodule being initialized.
