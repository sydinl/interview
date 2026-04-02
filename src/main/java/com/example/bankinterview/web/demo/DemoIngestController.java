package com.example.bankinterview.web.demo;

import com.example.bankinterview.dto.AccountTxnBatchDto;
import com.example.bankinterview.service.AccountTxnIngestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.RestController;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoIngestController {

    private final AccountTxnIngestService ingestService;

    @Value("classpath:sample-batch.json")
    private Resource sampleBatchResource;

    @GetMapping(value = "/sample", produces = MediaType.APPLICATION_JSON_VALUE)
    public String sample() throws Exception {
        try (InputStream in = sampleBatchResource.getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8).trim();
        }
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
