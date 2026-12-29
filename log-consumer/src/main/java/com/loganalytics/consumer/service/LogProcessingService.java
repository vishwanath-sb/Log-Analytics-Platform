package com.loganalytics.consumer.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.loganalytics.consumer.model.ApiLogData;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class LogProcessingService {
    private static final Logger log = LoggerFactory.getLogger(LogProcessingService.class);
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;
    private final WebClient lokiWebClient;

    public LogProcessingService(
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry,
            @Value("${app.loki-url:http://loki:3100/loki/api/v1/push}") String lokiUrl) {
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
        this.lokiWebClient = WebClient.builder().baseUrl(lokiUrl).build();
    }

    @KafkaListener(topics = {"request-logs", "error-logs", "performance-logs"},
            groupId = "${spring.kafka.consumer.group-id}")
    public void process(String message) {
        try {
            ApiLogData logData = objectMapper.readValue(message, ApiLogData.class);
            Counter.builder("http_requests_total")
                    .tag("method", logData.method())
                    .tag("path", logData.path())
                    .tag("status", String.valueOf(logData.statusCode()))
                    .register(meterRegistry)
                    .increment();

            Timer.builder("http_response_time_seconds")
                    .tag("method", logData.method())
                    .tag("path", logData.path())
                    .register(meterRegistry)
                    .record(logData.responseTime(), TimeUnit.MILLISECONDS);

            if (logData.statusCode() >= 400) {
                Counter.builder("http_errors_total")
                        .tag("path", logData.path())
                        .tag("status", String.valueOf(logData.statusCode()))
                        .register(meterRegistry)
                        .increment();
            }

            sendToLoki(logData);
        } catch (JsonProcessingException exception) {
            log.error("Could not deserialize Kafka log", exception);
        }
    }

    private void sendToLoki(ApiLogData logData) {
        String level = logData.statusCode() >= 400 ? "error" : "info";
        long timestampNanoseconds = System.currentTimeMillis() * 1_000_000L;
        Map<String, Object> payload = Map.of(
                "streams", java.util.List.of(Map.of(
                        "stream", Map.of(
                                "app", "api-server",
                                "level", level,
                                "method", logData.method(),
                                "path", logData.path()),
                        "values", java.util.List.of(java.util.List.of(
                                String.valueOf(timestampNanoseconds),
                                serialize(logData))))));

        lokiWebClient.post()
                .bodyValue(payload)
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                        ignored -> {},
                        error -> log.error("Failed to send log to Loki: {}", error.getMessage()));
    }

    private String serialize(ApiLogData logData) {
        try {
            return objectMapper.writeValueAsString(logData);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize Loki log", exception);
        }
    }
}
