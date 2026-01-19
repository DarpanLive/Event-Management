
# Event Management Backend System
### High-Performance Machine Event Ingestion, Deduplication & Analytics Service

## 1. Overview
This backend system processes high-volume machine events generated in a factory environment, ensuring accurate ingestion, strict validation, deduplication, and real-time analytical insights. The application is designed for thread-safe concurrent workloads, high throughput, and clear extensibility, meeting all the functional and non-functional requirements of the assignment.

## 2. Technology Stack
| Category | Technology                           |
| :--- |:-------------------------------------|
| **Language** | Java 11                              |
| **Framework** | Spring Boot                          |
| **Build Tool** | Maven                                |
| **Database** | Postgresql                           |
| **Testing** | JUnit 5 + Spring Boot Test           |
| **Concurrency Strategy** | Spring Transactions + DB Constraints |

This keeps the system lightweight, portable, and easy to run on any developer machine.

## 3. Architecture & Design Approach
The application follows a modular, layered architecture that separates concerns clearly:

`Controller` → `ControllerImpl` → `Service` → `ServiceImpl` → `Repository` → `Database`

### Key Design Principles
* Clear separation of API, business logic, and persistence
* DTOs & mappers ensure clean transformation boundaries
* Repository layer encapsulates all database interactions
* Service layer enforces domain rules, validation, and deduplication
* Transactional boundaries ensure atomic batch operations

This structure mirrors enterprise backend design standards.

## 4. Event Validation Rules
All incoming events undergo strict validation. An event is rejected if:
* `durationMs` < 0
* `durationMs` > 6 hours (21,600,000 ms)
* `eventTime` is more than 15 minutes in the future
* `receivedTime` from request is ignored and replaced with server-side timestamp

Rejected events are returned with clear rejection reasons.

## 5. Deduplication & Update Logic
Deduplication is performed per `eventId`, ensuring correctness even under concurrent ingestion.

| Case | Behavior |
| :--- | :--- |
| Same `eventId` + identical payload | **Deduped** (ignored) |
| Same `eventId` + different payload + newer `receivedTime` | **Existing record updated** |
| Same `eventId` + different payload + older `receivedTime` | **Ignored** |

### Payload comparison fields:
* `eventTime`
* `machineId`
* `durationMs`
* `defectCount`

This logic guarantees deterministic outcomes even when events arrive out of order.

## 6. Thread-Safety & Concurrency Guarantees
This system is explicitly designed to support multiple machines sending batches concurrently.

Thread safety is achieved through:
* Unique constraint on `eventId`
* Transactional ingestion ensuring atomicity
* Database-controlled synchronization, avoiding in-memory locks
* Ordered update logic based on `receivedTime`

Concurrency is validated using multi-threaded tests simulating 5–20 parallel ingestion operations.

## 7. Data Model

### Event Table Schema
| Column | Description |
| :--- | :--- |
| `event_id` | Unique identifier for deduplication |
| `event_time` | Timestamp of event occurrence |
| `received_time` | Server-assigned ingestion timestamp |
| `machine_id` | Machine identifier |
| `duration_ms` | Duration in milliseconds |
| `defect_count` | Defects produced; -1 = unknown |

### Indexing Strategy
* Unique index on `event_id`
* Composite index on `(machine_id, event_time)` for optimized queries

## 8. API Overview

### 1. Batch Ingestion
**POST** `/events/batch`

Processes a batch of events and returns:
* accepted
* deduped
* updated
* rejected
* rejection details

### 2. Machine Statistics
**GET** `/stats?machineId=M-001&start=...&end=...`

Returns:
* total events
* total defects (excluding -1)
* defect rate per hour
* health status (Healthy / Warning)

### 3. Top Defect Lines
**GET** `/stats/top-defect-lines?factoryId=F01&from=...&to=...&limit=10`

Provides defect analytics per factory line, including:
* total defects
* event count
* defects per 100 events

## 9. Performance Considerations
The system meets the requirement of processing 1,000 events in under 1 second using:
* Batch database operations
* Optimized queries with targeted indexing
* Minimal object transformation overhead
* Efficient dedupe/update decision flow

Benchmark results are documented in `BENCHMARK.md` as required.

## 10. Testing Strategy
The project includes comprehensive tests covering:
* Duplicate event handling
* Update logic using newer `receivedTime`
* Old payload ignoring
* Invalid duration & future time rejection
* DefectCount = -1 exclusion
* Query boundary correctness
* Concurrent ingestion integrity

These tests validate correctness, stability, and concurrency safety.

## 11. Local Setup & Usage

### Prerequisites
* Java 11+
* Maven

### Run Application
```bash
mvn clean install
mvn spring-boot:run
``` 
### Default server URL:
http://localhost:8080/event-management/swagger-ui/index.html#/

### Run Tests
```bash
mvn test
```
* The project runs fully offline with zero external dependencies.

## 12. Future Enhancements
With additional time, the system can evolve to include:
* Kafka-based asynchronous ingestion
* Aggregated caching for high-frequency stats queries
* Role-based access control & API versioning
* Full observability (metrics, tracing, dashboards)

These improvements would enhance scalability and production readiness.