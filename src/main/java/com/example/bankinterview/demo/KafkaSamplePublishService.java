package com.example.bankinterview.demo;

import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 将随机生成的批次 JSON 发送到 Kafka（启动任务与手动触发共用）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaSamplePublishService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final SampleBatchGenerator sampleBatchGenerator;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topic}")
    private String topic;

    public void publishRandomOnce(String logContext) {
        try {
            AccountTxnBatchDto batch = sampleBatchGenerator.nextBatch();
            String json = objectMapper.writeValueAsString(batch);
            kafkaTemplate
                    .send(topic, batch.getAccountNo(), json)
                    .get(15, TimeUnit.SECONDS);
            log.info(
                    "Published random sample to Kafka topic={} key={} ({})",
                    topic,
                    batch.getAccountNo(),
                    logContext);
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize random sample ({}): {}", logContext, e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while publishing to Kafka ({}): {}", logContext, e.getMessage());
        } catch (ExecutionException | TimeoutException e) {
            log.warn(
                    "Failed to publish random sample to Kafka ({}). Is broker running? {}",
                    logContext,
                    e.getMessage());
        }
    }
}
