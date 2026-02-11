**Distributed Rate Limiter**

A distributed rate limiter built with Spring Boot, Redis, and Lua scripting. This project focuses on correctness under concurrency and clean architectural design for multi-instance deployments.

**Overview**

Rate limiting becomes significantly more complex in distributed systems where multiple application instances share state. This implementation uses Redis as a centralized coordination layer and Lua scripts to guarantee atomic execution, preventing race conditions even under high concurrency.

Rate limiting is applied at the middleware level using a Spring filter, keeping business logic separate from infrastructure concerns.

**Key Features**

Token Bucket algorithm (atomic via Lua)

Sliding Window algorithm (fully atomic via Lua)

Strategy pattern for pluggable algorithm selection

Middleware-based enforcement

Redis-backed distributed state

No distributed locks required

**Architecture**

Request Flow:

Client
→ RateLimitingFilter
→ RateLimiter (strategy interface)
→ TokenBucket or SlidingWindow implementation
→ Redis (atomic Lua execution)

**Core principles:**

Stateless application nodes

Centralized shared state in Redis

Atomic state transitions using Lua

Configuration-driven strategy selection

Algorithms

Token Bucket

Allows controlled bursts

Constant memory usage

Suitable for flexible API rate control

Sliding Window

Strict N requests per time window

Exact enforcement

Suitable for quota-based APIs and tiered plans

**Why Lua Matters**

Without Lua, multiple Redis commands (e.g., remove, count, add) can interleave under concurrency. By executing the entire evaluation inside a Lua script, Redis guarantees atomic behavior within a single operation.

This eliminates race conditions without introducing distributed locks.

**Configuration**

Example application.properties:

rate.limit.strategy=sliding
rate.limit.windowSeconds=60
rate.limit.maxRequests=5
rate.limit.capacity=5
rate.limit.refillRate=1

Switching algorithms requires only a configuration change.

**Running Locally**

Start Redis
redis-server

Start the application
mvn clean spring-boot:run

Test
curl -H "userId: 123" http://localhost:8080/test

Send multiple rapid requests to observe strict enforcement under load.

**What This Project Demonstrates**

Correct distributed coordination

Atomic execution using Redis Lua scripting

Concurrency-safe rate limiting

Clean separation of infrastructure and application logic

Extensible strategy-based design

This repository models how real production systems implement reliable and scalable distributed rate limiting.