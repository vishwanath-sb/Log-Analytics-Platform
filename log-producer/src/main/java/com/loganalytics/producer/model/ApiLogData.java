package com.loganalytics.producer.model;

import java.time.Instant;

public record ApiLogData(
        String method,
        String path,
        int statusCode,
        long responseTime,
        Instant timestamp,
        String userAgent,
        String ip) {
}
