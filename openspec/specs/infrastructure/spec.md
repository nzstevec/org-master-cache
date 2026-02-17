# Infrastructure & Deployment

## Overview

The service is deployed on AWS using CloudFormation, running as a containerized application on ECS Fargate with an internal Application Load Balancer. The infrastructure includes an ElastiCache Redis cluster, a Lambda function for cache invalidation, and auto-scaling based on response-time metrics.

## Requirements

### Compute

- The service MUST run on ECS Fargate (serverless containers).
- Container resources: 2 vCPU, 4 GB memory.
- The Docker image MUST use Amazon Corretto 21 Alpine as the base.
- The container MUST run as a non-root user (`spring`).
- The container exposes port 8080.

### Networking

- The load balancer MUST be internal-only (not internet-facing).
- HTTPS termination at the ALB on port 443 with environment-specific ACM certificates.
- Containers run in private subnets with no public IP.
- VPC configuration is resolved from AWS Secrets Manager (`InternalVpcSettings`).

### Scaling

- Auto-scaling MUST be configured with minimum and maximum container counts.
  - Non-production: min 1, max 4
  - Production: min 2, max 4
- Scale-out triggers when average response time ≥ 300ms for 2 consecutive 60-second periods.
- Scale-in triggers when average response time < 300ms for the same evaluation window.
- Response time is captured via a CloudWatch Logs metric filter on `DurationOf22775` events.

### Health Checks

- Target group health check path: `/actuator/health`
- Health check interval: 30 seconds, timeout: 5 seconds.
- Healthy threshold: 2, unhealthy threshold: 2.
- Health check grace period: 600 seconds (allows for startup).

### Cache Infrastructure

- AWS ElastiCache Redis (single-node cluster).
- Non-production: `cache.t2.small`, Production: `cache.t2.medium`.
- Deployed in private subnets with a dedicated security group.
- Redis endpoint address and port are injected into both the ECS task and Lambda as environment variables.

### Lambda Infrastructure

- Runtime: Java 21, timeout: 30s, memory: 512 MB.
- Triggered by SQS event source mapping (batch size: 10).
- SQS queue ARN and URL resolved from SSM Parameter Store (`/org/cloud-bridge/CachingQueue*`).
- Dedicated IAM role with SQS and CloudWatch Logs permissions.

### CI/CD Pipeline

- AWS CodeBuild (`buildspec.yml`) orchestrates:
  1. Java 21 (Corretto) install
  2. Version generation via Python script
  3. Gradle build: `clean test bootjar :lambda-caching-listener:jar`
  4. Docker image build and push to ECR
  5. CloudFormation packaging
- Artifacts: packaged CloudFormation template, application resources, env config.

### Environments

| Environment | Operating Hours | Redis Size    | Min Containers |
|-------------|-----------------|---------------|----------------|
| `dev`       | 07:00–18:00/5   | t2.small      | 1              |
| `test01`    | 07:00–18:00/5   | t2.small      | 1              |
| `pp2`       | 07:00–18:00/5   | t2.small      | 1              |
| `prod`      | 24/7            | t2.medium     | 2              |

## Current State

- CloudFormation template is comprehensive (~555 lines) and includes all resources.
- Dockerfile is production-ready.
- CodeBuild pipeline is fully defined.
- All IAM roles, security groups, and networking resources are configured.
