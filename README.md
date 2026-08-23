# Medical Devices Analytics System (Radio Analytics)

Java microservice consuming **Apache Kafka** events that builds and maintains a read-model derived from medical device lifecycle events, providing operational and business insights for the Radio ecosystem.

The service consumes domain events published by [`radio-registry`](https://github.com/giuliopetteno/radio-registry) and transforms them into an analytical read-model optimized for reporting and monitoring.

Analytics are available both in real-time and through scheduled, persisted reports.

Application traces, metrics, and logs are exported via **OpenTelemetry** (OTLP) for consumption by the observability stack deployed in [`radio-infra`](https://github.com/giuliopetteno/radio-infra), where they are visualized in Grafana dashboards.

The microservice exposes REST endpoints for analytics consumption, accessible only within the Docker network in production, while exposed externally in local and production-like environments for development and testing.

> **🚧 Work in Progress**
>
> This project is currently under active development and serves as a demonstration of event-driven architecture and data pipeline practices in a modern Java backend context.
> New features, improvements, and additional integrations will be added over time.

## Features

- Read-model persistence for real-time analytics and scheduled reporting across medical devices, organizational structure, lifecycle trends, and event activity
- RESTful APIs with layered architecture
- Exception handling
- Event-driven architecture, resilient to duplicates, reordering, and processing failures
- Containerization
- Automated CI/CD pipeline
- Cloud deployment
- Full telemetry emission, designed for consumption by an external observability stack
- API documentation

## Architecture

```mermaid
flowchart LR
  Kafka[Apache Kafka]
  Client([Client])
  Grafana[Grafana]

  subgraph analytics["radio-analytics"]
    Actuator[Spring Boot Actuator]
    Consumer["Kafka Consumer<br/>(listener)"]
    DLQ["Dead Letter Event"]
    API[REST Controllers]
    subgraph Service["Service Layer"]
      EventProcessing["Event Processing"]
      Realtime[Realtime Analytics]
      Scheduler["Analytics Report<br/>(scheduler)"]
      Report["Analytics Report"]
      end
    Persistence["Hibernate / JPA"]

    subgraph Engine["Analytics Engine"]
      subgraph KPIs["KPI Queries"]
        Concurrency["Virtual Threads<br/>Structured Concurrency"]
      end
    end
  end

  Alloy[Alloy]
  DB[(PostgreSQL)]

  Client --> Grafana
  Kafka --> Consumer
  Grafana --> API
  Grafana --> Actuator

  Consumer --> EventProcessing
  Consumer -. failure .-> DLQ

  DLQ --> Persistence
  EventProcessing --> Persistence

  Persistence --> DB
  Report -- reads --> DB

  API --> Realtime
  API --> Report

  Scheduler -- writes --> DB
  Scheduler --> Engine
  Realtime --> Engine
  KPIs -- reads --> DB

  analytics -. OTLP .-> Alloy

  DB ~~~ Alloy

  style analytics fill:#fff,stroke:#d0d7de
  style Engine fill:#fff,stroke:#d0d7de
  style Service fill:#fff,stroke:#d0d7de

  classDef app fill:#f6f8fa,stroke:#d0d7de,color:#24292f
  classDef broker fill:#79c0ff,stroke:#79c0ff,color:#0d1117
  classDef persistence fill:#336791,stroke:#336791,color:#000
  classDef observability fill:#f9a825,stroke:#f9a825,color:#0d1117
  classDef concurrency fill:#a371f7,stroke:#a371f7,color:#0d1117
  classDef consumer fill:#6ec77a,stroke:#6ec77a,color:#0d1117

  class Consumer,DLQ,Engine,Concurrency,KPIs,EventProcessing,Persistence,API,Actuator,Scheduler,Realtime,Report app
  class Client app
  class Concurrency concurrency
  class Kafka broker
  class Consumer consumer
  class DB persistence
  class Grafana,Alloy observability
```

## Technology Stack

- Java 26
- Spring Boot 4
- Hibernate / JPA
- PostgreSQL
- Apache Kafka for event-driven communication, with idempotent consumer, deduplication, out of order event handling, and dead-letter processing
- Virtual Threads and Structured Concurrency for parallel task execution, deadlines, cancellation and partial degradation
- Environment-based configuration for default and production profiles
- Spring Boot Actuator for health, info and metrics endpoints, enabling production monitoring
- Containerization with Docker and Docker Compose
- Automated CI/CD with GitHub Actions
- Amazon Web Services (AWS) deployment:
  - EC2 (Docker Compose orchestration, IAM-only access via SSM)
  - ECR for container image registry
  - RDS (PostgreSQL, private subnet, EC2-scoped security group, SSM tunnel for local dev)
  - GitHub Actions → OIDC → ECR → SSM Run Command deploy
  - Secrets management via AWS Systems Manager Parameter Store
- OpenTelemetry (OTLP) integration for distributed tracing, metrics, and structured logging
- Gradle build system with Kotlin DSL
- Swagger / OpenAPI for interactive API documentation and endpoint testing
- Lombok for boilerplate code reduction

## Planned Enhancements

- Test suite: 
  - Unit tests (JUnit 5 and Mockito)
  - Slice tests (@WebMvcTest and @DataJpaTest)
  - Integration tests (@SpringBootTest and Testcontainers)
