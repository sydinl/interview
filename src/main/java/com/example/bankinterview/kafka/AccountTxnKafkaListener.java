package com.example.bankinterview.kafka;

import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.example.bankinterview.service.AccountTxnIngestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountTxnKafkaListener {

    private final ObjectMapper objectMapper;
    private final AccountTxnIngestService ingestService;

    @KafkaListener(topics = "${app.kafka.topic}")
    public void onMessage(String payload) {
        try {
            AccountTxnBatchDto dto = objectMapper.readValue(payload, AccountTxnBatchDto.class);
            ingestService.ingest(dto);
            log.info("Ingested batch for account {}", dto.getAccountNo());
        } catch (Exception e) {
            log.error("Failed to process Kafka message: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
