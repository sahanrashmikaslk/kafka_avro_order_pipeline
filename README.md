## Kafka + Avro Order Pipeline

This repository satisfies the Big data module assignment 01 brief with three coordinated apps plus a shared Avro schema:

1. **orders-ui** - React dashboard to create demo orders, show the producer's "recently sent orders" feed, live consumer statistics, and DLQ entries.
2. **orders-producer-service** - Spring Boot REST API that validates JSON orders, converts them to Avro bytes, publishes them to Kafka, and exposes the recent-order log for the UI.
3. **orders-consumer-service** - Spring Boot Kafka consumer that deserializes the Avro payloads, keeps a running total/average, retries transient failures, and moves poison messages into a DLQ that is also exposed via REST.

`order-model` stores the single source of truth Avro schema so both Spring Boot apps compile against the same generated class.

---

### Repository layout

```
.
|- docker-compose.yml              # Single-node Kafka for local demos
|- order-model/                    # Avro schema + generated Java class
|- orders-producer-service/        # Spring Boot producer REST API
|- orders-consumer-service/        # Spring Boot consumer & stats API
|- orders-ui/                      # React dashboard (Vite)
```

---

### Avro schema (`order-model/src/main/avro/order.avsc`)

```json
{
  "namespace": "com.orders.avro",
  "type": "record",
  "name": "Order",
  "fields": [
    { "name": "orderId", "type": "string" },
    { "name": "product", "type": "string" },
    { "name": "price", "type": "float" }
  ]
}
```

Running `./mvnw clean install` generates `com.orders.avro.Order`, making the class available for both services.

---

### Prerequisites

- **Java 11+** (Spring Boot 3.2.x also supports Java 17).
- **Node.js 20.19+**. Node 20.14 will work but Vite prints a warning about unsupported engines.
- **Docker Desktop** (optional, but easiest way to launch Kafka quickly).
- **No global Maven install is required** anymore because `mvnw`/`mvnw.cmd` are checked in. Ensure `java` is on the PATH and the wrapper will download Maven 3.9.6 automatically.

**Recommended VS Code extensions (optional, yet nice to have for demos):**

1. Extension Pack for Java - IntelliSense, refactors, and debugging for Spring.
2. Spring Boot Extension Pack - bean graph, live app info.
3. ESLint - keeps the React UI consistent.
4. Docker - manage the Kafka container directly inside VS Code.

---

### 1. Start Kafka locally

```powershell
docker compose up -d
```

Create the two topics:

```powershell
docker exec kafka kafka-topics.sh --create --topic orders --partitions 1 --replication-factor 1 --if-not-exists --bootstrap-server localhost:9092
docker exec kafka kafka-topics.sh --create --topic orders.dlq --partitions 1 --replication-factor 1 --if-not-exists --bootstrap-server localhost:9092
```

Already have Kafka elsewhere? Just override `KAFKA_BOOTSTRAP`, `ORDERS_TOPIC`, and `ORDERS_DLQ_TOPIC` via environment variables (or edit `application.yml`).

---

### 2. Build everything

```powershell
./mvnw clean install    # Windows: .\mvnw.cmd clean install
```

> If the wrapper cannot reach Maven Central (e.g., DNS issues to `repo.maven.apache.org`), retry once your network is stable or point Maven to an internal mirror via `settings.xml`.

For the React UI:

```powershell
cd orders-ui
npm install
npm run build           # or npm run dev for hot reload
```

---

### 3. Run the services

| Component         | Command                                                 | Notes                                                                                                         |
| ----------------- | ------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| Producer REST API | `cd orders-producer-service && ../mvnw spring-boot:run` | Serves `POST /api/orders` and `GET /api/orders/recent` on port `8081`.                                        |
| Consumer service  | `cd orders-consumer-service && ../mvnw spring-boot:run` | Exposes `GET /api/stats` and `GET /api/dlq` on port `8082`.                                                   |
| React UI          | `cd orders-ui && npm run dev`                           | Dev server at `http://localhost:5173`. Set `VITE_PRODUCER_URL` / `VITE_CONSUMER_URL` if backend ports differ. |

`application.yml` in each Spring Boot service contains every Kafka-related knob (bootstrap servers, topic names, DLQ size, retry window, simulated failure keyword), so you can override them per environment using environment variables.

---

### 4. Demo ideas

- Submit random orders in the UI to show how the producer's recent feed updates.
- Keep `http://localhost:8082/api/stats` open while sending orders to highlight the running total and average.
- Trigger retries plus the Dead Letter Queue by sending an order whose `product` equals `FAIL`. The consumer throws intentionally, Spring Kafka retries a few times, and then the record lands in `orders.dlq`. The UI polls `/api/dlq`, so the tile updates automatically.

---

### Troubleshooting & extensions

- **Kafka connectivity:** ensure `KAFKA_BOOTSTRAP` points to a reachable broker. When running Docker Desktop locally, `localhost:9092` matches the provided compose file.
- **Node/Vite warning:** upgrade Node if the dev server warns that Vite expects 20.19+. Things still build, but matching the supported version avoids noisy logs.
- **Testing:** run `../mvnw test` inside each Spring Boot project to execute unit tests once network access to Maven Central is available.
- **Observability:** add Spring Boot Actuator or Micrometer if you need health endpoints and metrics.
- **Schema evolution:** whenever `order-model/src/main/avro/order.avsc` changes, rerun `./mvnw clean install` so both producer and consumer regenerate the matching Avro class.
