package com.example.bankinterview.web.demo;

import com.example.bankinterview.demo.KafkaSamplePublishService;
import com.example.bankinterview.demo.SampleBatchGenerator;
import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.example.bankinterview.service.AccountTxnIngestService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoIngestController {

    private final AccountTxnIngestService ingestService;
    private final SampleBatchGenerator sampleBatchGenerator;
    private final ObjectMapper objectMapper;
    private final KafkaSamplePublishService kafkaSamplePublishService;

    /**
     * 每次返回一条新生成的随机 JSON（与发往 Kafka 的格式一致）。
     */
    @GetMapping(value = "/sample", produces = MediaType.APPLICATION_JSON_VALUE)
    public String sample() throws JsonProcessingException {
        return objectMapper.writeValueAsString(sampleBatchGenerator.nextBatch());
    }

    /**
     * 再向 Kafka 发送一条随机样例（Broker 未启动时仅记录日志，接口仍返回成功提示）。
     */
    @PostMapping("/publish-to-kafka")
    public Map<String, String> publishToKafka() {
        kafkaSamplePublishService.publishRandomOnce("http-manual");
        return Map.of("ok", "true", "message", "Publish requested; check logs if broker is down.");
    }

    @PostMapping(value = "/ingest", consumes = MediaType.APPLICATION_JSON_VALUE)
    public IngestResponse ingest(@RequestBody AccountTxnBatchDto body) {
        ingestService.ingest(body);
        return new IngestResponse(true, "Ingested for account " + body.getAccountNo());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<IngestResponse> badIngest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new IngestResponse(false, e.getMessage()));
    }

    public record IngestResponse(boolean ok, String message) {}
}
