# Bank interview exercise (Spring Boot + Kafka + H2)

JDK 17, Spring Boot 3, consume JSON batches from Kafka, persist **accounts** and **account_transactions**, optional read-only report API.

**面试者实现说明（本题已去掉核心代码）**：见 [INTERVIEW.md](INTERVIEW.md)。完成 `AccountTxnIngestService` 后，下方 Web 演示页的「提交入库」才会真正写入 H2。

## Web demo (no Kafka required)

Open **`http://localhost:8080/`** after starting the app.

- **加载随机样例 / 提交入库**: `GET /api/demo/sample` 每次返回**新生成**的一条随机 JSON（与发往 Kafka 的结构一致）；`POST /api/demo/ingest` 写入 H2（实现 `ingest` 后生效）。
- **向 Kafka 发一条随机**: `POST /api/demo/publish-to-kafka`，便于 Broker 已就绪时再补发消息。
- **执行查询**: `POST /api/demo/query` runs **SELECT-only** SQL (basic validation; **local interview use only**, not for production or public networks).

## Random samples to Kafka (startup)

若已配置并连上 Kafka（`localhost:9092`），应用启动约 **`app.demo.startup-publish-delay-ms`（默认 5000ms）** 后，会自动向 `bank-txn-events` 发送 **`app.demo.startup-publish-count`（默认 3）** 条随机 JSON，便于面试者实现消费端时 Topic 内已有数据。可在 [`application.yml`](src/main/resources/application.yml) 中关闭或调整：`app.demo.publish-random-on-startup: false`。**本地未启动 Kafka 时建议设为 `false`**，以免每条发送最多等待约 15 秒才超时。

You can still use Kafka console and the H2 console as below.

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

应用启动后会**自动发送随机 JSON**（见上一节）；也可用手动方式：

```bash
docker compose exec kafka kafka-console-producer --bootstrap-server kafka:29092 --topic bank-txn-events
```

[`examples/sample-batch.json`](examples/sample-batch.json) 为**固定结构示例**（一行一条），可复制粘贴；字段含义与随机生成器一致。

## H2 console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bankdb`
- User: `sa`, password: empty

## Verify ingestion

```http
GET http://localhost:8080/reports/summary-by-customer
```

面试者实现报表查询前，该接口返回空列表；也可使用 Web 页「执行查询」或 H2 控制台写 SQL 验证。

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
- `com.example.bankinterview.web` — report REST（面试者选做）
- `com.example.bankinterview.demo` — random batch generator + Kafka sample publisher
- `com.example.bankinterview.web.demo` — HTTP sample ingest + ad-hoc SELECT API
- `src/main/resources/static` — interview demo page (`/`)
- [INTERVIEW.md](INTERVIEW.md) — 面试者须完成项说明
