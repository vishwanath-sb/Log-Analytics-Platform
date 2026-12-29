package com.loganalytics.api.filter;

import com.loganalytics.api.model.ApiLogData;
import com.loganalytics.api.model.LogEnvelope;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private final WebClient logProducerWebClient;
    private final MeterRegistry meterRegistry;

    public RequestLoggingFilter(WebClient logProducerWebClient, MeterRegistry meterRegistry) {
        this.logProducerWebClient = logProducerWebClient;
        this.meterRegistry = meterRegistry;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        long start = System.nanoTime();
        chain.doFilter(request, response);

        long responseTimeMillis = (System.nanoTime() - start) / 1_000_000;
        ApiLogData data = new ApiLogData(
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                responseTimeMillis,
                Instant.now(),
                request.getHeader("User-Agent"),
                request.getRemoteAddr());

        String type = response.getStatus() >= 400 ? "error" : "request";
        logProducerWebClient.post()
                .uri("")
                .bodyValue(new LogEnvelope(type, data))
                .retrieve()
                .toBodilessEntity()
                .subscribe(
                        ignored -> {},
                        error -> log.warn("Failed to send log to producer: {}", error.getMessage()));

        Timer.builder("http.server.request.duration")
                .tag("method", request.getMethod())
                .tag("path", request.getRequestURI())
                .tag("status", String.valueOf(response.getStatus()))
                .register(meterRegistry)
                .record(responseTimeMillis, TimeUnit.MILLISECONDS);
    }
}
