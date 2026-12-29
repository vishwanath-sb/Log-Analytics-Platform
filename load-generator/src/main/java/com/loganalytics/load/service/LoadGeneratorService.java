package com.loganalytics.load.service;

import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class LoadGeneratorService {
    private static final Logger log = LoggerFactory.getLogger(LoadGeneratorService.class);
    private final WebClient apiClient;
    private final Random random = new Random();
    private final List<Endpoint> endpoints = List.of(
            new Endpoint("GET", "/api/users", 10),
            new Endpoint("GET", "/api/products", 8),
            new Endpoint("POST", "/api/orders", 5),
            new Endpoint("GET", "/api/customers/1", 6),
            new Endpoint("GET", "/api/customers/2", 4),
            new Endpoint("GET", "/api/customers/3", 3),
            new Endpoint("GET", "/api/analytics", 2));

    public LoadGeneratorService(
            @Value("${app.api-url:http://api-server:3001}") String apiUrl) {
        this.apiClient = WebClient.builder().baseUrl(apiUrl).build();
    }

    @Scheduled(fixedDelayString = "${app.request-interval-ms:500}")
    public void sendRandomRequest() {
        Endpoint endpoint = selectEndpoint();
        log.info("Sending {} request to {}", endpoint.method(), endpoint.path());

        var spec = "POST".equals(endpoint.method())
                ? apiClient.post().uri(endpoint.path()).bodyValue(java.util.Map.of("data", "sample data"))
                : apiClient.get().uri(endpoint.path());

        spec.retrieve()
                .toBodilessEntity()
                .subscribe(
                        response -> log.info("Request to {} completed", endpoint.path()),
                        error -> log.warn("Request to {} failed: {}", endpoint.path(), error.getMessage()));
    }

    private Endpoint selectEndpoint() {
        int totalWeight = endpoints.stream().mapToInt(Endpoint::weight).sum();
        int selectedWeight = random.nextInt(totalWeight);
        int cumulativeWeight = 0;
        for (Endpoint endpoint : endpoints) {
            cumulativeWeight += endpoint.weight();
            if (selectedWeight < cumulativeWeight) {
                return endpoint;
            }
        }
        return endpoints.getFirst();
    }

    private record Endpoint(String method, String path, int weight) {
    }
}
