# 面试者须完成的内容（参考答案已移除）

以下模块在源码中已留空或占位，请按业务需求自行实现。已保留：实体与表结构、DTO、Repository 接口、配置、演示页与只读 SQL 接口（便于自测）。

## 必做

### 1. Kafka 消费 (`AccountTxnKafkaListener`)

- 从 Topic 读取 **JSON 字符串**（结构与 `GET /api/demo/sample` / 随机生成器一致，可参考 `examples/sample-batch.json` 字段）。
- 反序列化为 `AccountTxnBatchDto`（可用 `ObjectMapper`）。
- 调用 `AccountTxnIngestService#ingest`。

### 2. 入账服务 (`AccountTxnIngestService#ingest`)

- 按 `accountNo` **查找或创建** `Account`（注意 `customerId`、`currency`、`accountType` 等；`accountType` 缺省可视为 `SAVINGS`）。
- 将每条 `TransactionLineDto` 转为 `AccountTransaction` 并关联到账户；**金额为正**，借贷由 `txnType` 表示。
- **`txn_ref` 全局唯一**：重复流水应跳过或保证幂等（与表上唯一约束一致）。
- 建议在同一 `@Transactional` 中完成头、明细写入。

## 选做

### 3. 报表接口 (`FinancialReportController` / `AccountRepository`)

- 实现「按 `customer_id` 汇总 **CREDIT** 金额」的查询（JPQL 或 `@Query`），与 README 中 SQL 面试题一致；或先返回空列表，在 H2 / 演示页 SQL 中手写完成。

## 自测方式

- **Kafka 有数据**：先 `docker compose up -d` 再启动应用；约数秒后 Topic 会收到若干条**随机** JSON（见 `application.yml` 中 `app.demo.*`）。也可在 Web 页点「向 Kafka 发一条随机」或调 `POST /api/demo/publish-to-kafka`。
- **不启 Kafka**：浏览器打开 `http://localhost:8080/`，「加载随机样例」「提交入库」走 HTTP 入库（实现 `ingest` 后生效）。
