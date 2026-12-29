package com.loganalytics.producer.controller;

import com.loganalytics.producer.model.LogEnvelope;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LogController {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    public LogController(
            KafkaTemplate<String, String> kafkaTemplate,
            com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/logs")
    public Map<String, String> receiveLog(@RequestBody LogEnvelope envelope) {
        if (envelope == null || envelope.type() == null || envelope.data() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing required fields");
        }

        String topic = switch (envelope.type()) {
            case "error" -> "error-logs";
            case "performance" -> "performance-logs";
            default -> "request-logs";
        };

        try {
            kafkaTemplate.send(topic, objectMapper.writeValueAsString(envelope.data())).get();
            return Map.of("status", "success");
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to process log",
                    exception);
        }
    }
}
