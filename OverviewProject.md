# DoDoDo — Project Overview

## Architecture

This application follows a **microservice architecture**.

---

## Services

### KeycloakAuth
- Hosts a **Keycloak** instance for identity and access management
- Responsible for token issuance, login flows, and user management
- Exposes JWKS endpoint consumed by Kong for token verification

### KongGateway
- Standalone **Kong API Gateway** — single entry point for all client requests
- Verifies JWT tokens via Keycloak's JWKS endpoint
- Routes requests to downstream services
- Enforces cross-cutting concerns: rate limiting, CORS, request filtering

### OrderService
- Handles all **Order** domain logic (create, read, update, cancel orders, etc.)
- Accessed exclusively through KongGateway

### FraudService
- Consumes `order.created` events from Kafka
- Tracks order rate per user in **Redis** (sliding 5-minute window)
- Publishes `fraud.detected` event when a user exceeds 5 orders / 5 min
- Exposes `/actuator/prometheus` for Prometheus scraping

### NotificationService
- Consumes `order.created` → logs order confirmation notification
- Consumes `fraud.detected` → logs security alert notification
- Receives AlertManager webhooks at `POST /alerts/webhook`
- Exposes `/actuator/prometheus` for Prometheus scraping

### MonitoringService
- **Prometheus** (`:9090`) — scrapes `/actuator/prometheus` from all Spring Boot services
- **Grafana** (`:3000`) — dashboards; pre-provisioned with Prometheus + Loki datasources
- **AlertManager** (`:9093`) — routes alerts to NotificationService webhook; supports email
- **Loki** (`:3100`) + **Promtail** — aggregates JSON logs from all service `logs/` directories

---

## Folder Structure

```
DoDoDo/
├── KeycloakAuth/           # Keycloak + Spring Boot auth app
│   ├── docker-compose.yml  # Oracle, Redis, Kafka, Keycloak — defines ash-network
│   └── src/
├── KongGateway/            # API Gateway
│   ├── docker-compose.yml  # Kong — joins ash-network
│   └── kong.yml            # DB-less declarative config (routes, JWT plugin)
├── OrderService/           # Order domain (port 8081)
├── FraudService/           # Fraud & security detection (port 8082)
├── NotificationService/    # Alerts & notifications (port 8083)
└── MonitoringService/      # Observability stack
    ├── docker-compose.yml  # Prometheus, Grafana, AlertManager, Loki, Promtail
    ├── prometheus/
    ├── alertmanager/
    ├── grafana/
    ├── loki/
    └── promtail/
```

## Kafka Event Flow

```
KeycloakAuth (POST /orders)
    └─► [order.created]
            ├─► OrderService      → log.info received
            ├─► FraudService      → Redis rate check → [fraud.detected] if limit exceeded
            └─► NotificationService → log order confirmation

FraudService
    └─► [fraud.detected]
            └─► NotificationService → log security alert
```

## Startup Order

1. `KeycloakAuth/` — starts first; creates the shared Docker network `ash-network`
2. `KongGateway/` — starts after Keycloak is healthy; joins `ash-network`
3. `MonitoringService/` — starts independently; joins `ash-network`
4. Spring Boot apps — `KeycloakAuth:8080`, `OrderService:8081`, `FraudService:8082`, `NotificationService:8083`