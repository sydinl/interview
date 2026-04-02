package com.example.bankinterview.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * 面试者实现：注入 {@link com.fasterxml.jackson.databind.ObjectMapper}、
 * {@link com.example.bankinterview.service.AccountTxnIngestService}，解析 JSON 后调用 ingest。
 */
@Slf4j
@Component
public class AccountTxnKafkaListener {

    @KafkaListener(topics = "${app.kafka.topic}")
    public void onMessage(String payload) {
        // TODO 面试者:
        // 1. 将 payload 反序列化为 com.example.bankinterview.dto.AccountTxnBatchDto
        // 2. 调用 ingestService.ingest(dto)
        // 3. 适当记录日志；勿静默吞掉异常（视团队规范决定是否重试）
        log.warn("Kafka message ignored — implement AccountTxnKafkaListener.onMessage. payload length={}",
                payload != null ? payload.length() : 0);
    }
}
