package com.loganalytics.api.controller;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final Random random = new Random();

    @GetMapping("/users")
    public Map<String, Object> users() throws InterruptedException {
        delay(10, 100);
        return Map.of("users", List.of("John", "Jane", "Bob"));
    }

    @GetMapping("/products")
    public Map<String, Object> products() throws InterruptedException {
        delay(20, 200);
        return Map.of("products", List.of(
                Map.of("id", 1, "name", "Laptop", "price", 999),
                Map.of("id", 2, "name", "Phone", "price", 699),
                Map.of("id", 3, "name", "Tablet", "price", 399),
                Map.of("id", 4, "name", "Headphones", "price", 149)));
    }

    @PostMapping("/orders")
    public ResponseEntity<Map<String, Object>> orders(@RequestBody(required = false) Map<String, Object> body)
            throws InterruptedException {
        delay(50, 300);
        if (random.nextDouble() < 0.1) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error", "message", "Order processing failed"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("order", Map.of(
                "id", random.nextInt(1000),
                "status", "created",
                "timestamp", Instant.now())));
    }

    @GetMapping("/customers/{id}")
    public Map<String, Object> customer(@PathVariable String id) throws InterruptedException {
        delay(30, 150);
        if (random.nextDouble() < 0.2) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No customer with ID " + id);
        }
        return Map.of("customer", Map.of(
                "id", id,
                "name", "Customer " + id,
                "email", "customer" + id + "@example.com",
                "joinDate", Instant.now()));
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() throws InterruptedException {
        delay(500, 1500);
        return Map.of("analytics", Map.of(
                "visitors", random.nextInt(1000),
                "pageviews", random.nextInt(5000),
                "bounceRate", random.nextDouble() * 100,
                "avgSessionDuration", random.nextInt(300)));
    }

    @GetMapping("/inventory/{productId}")
    public Map<String, Object> inventory(@PathVariable String productId) throws InterruptedException {
        delay(50, 250);
        if (random.nextDouble() < 0.15) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No product with ID " + productId);
        }
        return Map.of("inventory", Map.of(
                "productId", productId,
                "quantity", random.nextInt(100),
                "warehouse", List.of("North", "South", "East", "West").get(random.nextInt(4))));
    }

    @PostMapping("/feedback")
    public ResponseEntity<Map<String, Object>> feedback(@RequestBody(required = false) Map<String, Object> body)
            throws InterruptedException {
        delay(50, 200);
        if (random.nextDouble() < 0.25) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Validation error",
                    "message", "Missing required fields"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("feedback", Map.of(
                "id", random.nextInt(1000),
                "status", "received",
                "timestamp", Instant.now())));
    }

    private void delay(int minimumMillis, int maximumMillis) throws InterruptedException {
        Thread.sleep(minimumMillis + random.nextInt(Math.max(1, maximumMillis - minimumMillis)));
    }
}
