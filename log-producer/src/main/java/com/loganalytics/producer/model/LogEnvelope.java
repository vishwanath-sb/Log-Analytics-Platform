package com.loganalytics.producer.model;

public record LogEnvelope(String type, ApiLogData data) {
}
