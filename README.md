# Distributed Rate Limiter

A distributed rate limiter built using:

- Spring Boot
- Redis
- Lua scripting
- Token Bucket algorithm

## Features

- Atomic token bucket using Redis Lua
- Per-user rate limiting
- Stateless service instances
- Distributed-safe

## Run

1. Start Redis:
   redis-server

2. Run app:
   mvn spring-boot:run

3. Test:
   curl -H "userId: 123" http://localhost:8080/api/test
