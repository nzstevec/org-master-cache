# Redis Caching

## Overview

The service uses Redis (AWS ElastiCache) as a cache layer for organisation and contact master data. The Lettuce client library provides the Redis connection. Cache entries are populated via event-driven updates (see `cache-invalidation` spec) and read by the API layer.

## Requirements

### Connection

- The service MUST connect to Redis using the Lettuce client.
- The Redis host and port MUST be configurable via environment variables (`REDIS_HOST`, `REDIS_PORT`) or Spring properties (`redis.host`, `redis.port`).
- Default values MUST be `localhost:6379` when not configured.
- The service MUST handle Redis connection failures gracefully (return fallback responses, not crash).

### Cache Operations

- The service SHOULD read organisation data from Redis on API requests.
- Cache keys and data serialization format are TBD (not yet implemented).
- The service SHOULD support cache-miss scenarios by falling back to an upstream data source.

### Health

- The `/api/ping` endpoint provides a basic Redis connectivity check.
- It reads a key (`mykey`) from Redis and returns its value, or appropriate fallback messages:
  - Key found → returns the value
  - Key not found → returns `"mykey not found"`
  - Redis unavailable → returns `"redis unavailable"`

## Infrastructure

- **Dev**: `localhost:6379` (local Redis)
- **Deployed environments**: AWS ElastiCache Redis cluster
  - Non-production: `cache.t2.small` (single node)
  - Production: `cache.t2.medium` (single node)
  - Deployed in private subnets with dedicated security group

## Current State

- `PingService` in the `core` module connects to Redis via Lettuce and performs a basic `GET mykey` operation.
- `ApplicationConfig` wires `PingService` with Redis host/port from Spring properties.
- **No caching logic exists yet** — no cache read/write for organisations or contacts.
- Connection management creates a new `RedisClient` per call (needs connection pooling).
