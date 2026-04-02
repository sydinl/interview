package com.example.bankinterview.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 启动后延迟向 Kafka 发送若干条随机样例，便于面试者实现消费端时 Topic 已有数据。
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo.publish-random-on-startup", havingValue = "true", matchIfMissing = true)
public class RandomSampleKafkaPublisher implements ApplicationRunner {

    private final KafkaSamplePublishService kafkaSamplePublishService;

    @Value("${app.demo.startup-publish-delay-ms:5000}")
    private long startupPublishDelayMs;

    @Value("${app.demo.startup-publish-count:3}")
    private int startupPublishCount;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (startupPublishDelayMs > 0) {
            Thread.sleep(startupPublishDelayMs);
        }
        for (int i = 0; i < startupPublishCount; i++) {
            kafkaSamplePublishService.publishRandomOnce("startup-" + i);
        }
    }
}
