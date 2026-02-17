# Cache Invalidation (Lambda Listener)

## Overview

A standalone AWS Lambda function listens to an SQS queue for data-change events from upstream systems (e.g., Cloud Bridge). When a message arrives, the Lambda updates or invalidates the corresponding entries in the Redis cache, ensuring the API serves fresh data.

## Requirements

### Event Processing

- The Lambda MUST consume messages from the configured SQS queue (caching queue).
- The Lambda MUST process messages in batches (configured batch size: 10).
- For each SQS record, the Lambda MUST extract `messageId` and `body`.
- The Lambda MUST parse the message body and determine which cache entries to update or invalidate.
- The Lambda MUST connect to Redis to perform the cache update.
- The Lambda MUST handle failures gracefully — a single message failure should not prevent processing of remaining messages in the batch.

### Message Format

- Message format is TBD — currently the handler logs `messageId` and `body` without parsing.
- The message body is expected to identify the entity type and entity ID that changed.

### Infrastructure

- **Runtime**: Java 21
- **Handler**: `nz.govt.nzqa.orgmastercache.lambda.CachingQueueEventHandler::handleRequest`
- **Timeout**: 30 seconds
- **Memory**: 512 MB
- **Trigger**: SQS event source mapping (batch size 10)
- **Permissions**: SQS (ReceiveMessage, DeleteMessage, GetQueueAttributes, ChangeMessageVisibility), CloudWatch Logs
- **Environment variables**: `CACHING_QUEUE_URL`, `REDIS_HOST`, `REDIS_PORT`
- Queue ARN is resolved from SSM Parameter Store (`/org/cloud-bridge/CachingQueueArn`)

### Deployment

- Packaged as `lambda-caching-listener.jar` (standalone, no Spring Boot)
- Deployed via CloudFormation alongside the ECS service

## Current State

- Lambda handler exists at `lambda-caching-listener/.../CachingQueueEventHandler.java`.
- **Stub implementation**: logs received messages, no actual cache update logic.
- No Redis client dependency in the module's `build.gradle` yet.
- CloudFormation resources for the Lambda, IAM role, and SQS mapping are fully defined.
