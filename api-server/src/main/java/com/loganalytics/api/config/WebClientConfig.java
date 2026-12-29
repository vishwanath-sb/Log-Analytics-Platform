package com.loganalytics.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    public WebClient logProducerWebClient(
            @Value("${app.log-producer-url:http://log-producer:3002/logs}") String logProducerUrl,
            WebClient.Builder builder) {
        return builder.baseUrl(logProducerUrl).build();
    }
}
