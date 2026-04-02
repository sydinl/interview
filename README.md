# Bank interview exercise (Spring Boot + Kafka + H2)

JDK 17, Spring Boot 3, consume JSON batches from Kafka, persist **accounts** and **account_transactions**, optional read-only report API.

## Web demo (no Kafka required)

Open **`http://localhost:8080/`** after starting the app.

- **加载样例 / 提交入库**: calls `GET /api/demo/sample` and `POST /api/demo/ingest` (same payload as Kafka; writes to H2).
- **执行查询**: `POST /api/demo/query` runs **SELECT-only** SQL (basic validation; **local interview use only**, not for production or public networks).

You can still use Kafka and the H2 console as below; the page is an alternative way to load sample data and run SQL.

## Run Kafka (Docker)

From the project root:

```bash
docker compose up -d
```

Wait until Kafka is healthy, then start the app (expects `localhost:9092`):

```bash
mvn spring-boot:run
```

Override bootstrap servers if needed:

```bash
set KAFKA_BOOTSTRAP_SERVERS=localhost:9092
mvn spring-boot:run
```

## Topic

Default topic name: `bank-txn-events` (see `application.yml` → `app.kafka.topic`). With `KAFKA_AUTO_CREATE_TOPICS_ENABLE: "true"`, the broker creates the topic on first publish.

### Send a sample message (Kafka console producer)

With the stack running:

```bash
docker compose exec kafka kafka-console-producer --bootstrap-server kafka:29092 --topic bank-txn-events
```

A one-line sample file is in [`examples/sample-batch.json`](examples/sample-batch.json). Paste one JSON object per line (single line, no line breaks inside the message):

```json
{"accountNo":"6222021234567890","customerId":"C100","currency":"CNY","accountType":"SAVINGS","transactions":[{"txnRef":"TXN-001","txnType":"CREDIT","amount":5000.00,"valueDate":"2026-04-01","narrative":"工资"},{"txnRef":"TXN-002","txnType":"DEBIT","amount":100.00,"valueDate":"2026-04-01","narrative":"ATM取款"}]}
```

## H2 console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bankdb`
- User: `sa`, password: empty

## Verify ingestion

```http
GET http://localhost:8080/reports/summary-by-customer
```

Returns JSON: credit (`txn_type = CREDIT`) totals grouped by `customer_id` (JPQL implementation).

---

## SQL interview tasks (candidate)

Use the H2 console or any SQL client. **Amounts are positive; direction is given by `txn_type` (`DEBIT` / `CREDIT`).**

### Warm-up

List all rows from `accounts` joined to `account_transactions` for a given `customer_id` (e.g. `C100`).

### Main (JOIN + GROUP BY + aggregate)

1. **Per customer, total credit amount**  
   `SUM(amount)` where `txn_type = 'CREDIT'`, grouped by `customer_id` (requires join between `accounts` and `account_transactions`).

2. **Per account type, number of accounts and average transactions per account**  
   Join both tables, `COUNT(DISTINCT accounts.id)` or count accounts, and `COUNT(transaction id)` or `COUNT(*)`, then `GROUP BY account_type`.  
   (Hint: average txn count per account = `CAST(COUNT(txns) AS DOUBLE) / COUNT(DISTINCT account_id)` or similar.)

3. **Optional stretch**  
   Per customer, separate debit and credit totals using `SUM(CASE WHEN txn_type = 'CREDIT' THEN amount ELSE 0 END)` and the same for `DEBIT`.

### Sample data hints

Insert several `accounts` (different `customer_id` / `account_type`) and multiple `account_transactions` so aggregates are non-trivial. Or run the Kafka producer multiple times with different `accountNo` / `txnRef` values.

---

## Idempotency

`txn_ref` is unique on `account_transactions`. Duplicate `txn_ref` in a message is skipped (no second insert).

## Project layout

- `com.example.bankinterview.domain` — JPA entities
- `com.example.bankinterview.dto` — JSON DTOs
- `com.example.bankinterview.kafka` — `@KafkaListener`
- `com.example.bankinterview.service` — transactional ingest
- `com.example.bankinterview.web` — report REST
- `com.example.bankinterview.web.demo` — HTTP sample ingest + ad-hoc SELECT API
- `src/main/resources/static` — interview demo page (`/`)
