# Log Analytics Platform

A comprehensive real-time logging and monitoring system for API services using Kafka, Prometheus, Loki, and Grafana.

## Project Overview

This Java implementation collects, processes, and visualizes API log data in real-time using Spring Boot microservices. The system includes:

- A REST API server with multiple endpoints and varying response patterns
- A Kafka-based log ingestion pipeline
- Prometheus and Loki for metrics and log storage
- Grafana dashboards for real-time visualization

## Architecture

The system follows this data flow:
1. API Server generates logs for each request
2. Log Producer sends logs to Kafka topics
3. Log Consumer processes logs from Kafka and stores them in databases
4. Grafana visualizes metrics and logs from Prometheus and Loki

## Components

### API Server
- Spring Boot REST API with multiple endpoints
- Simulated response times and error rates
- Custom logging middleware

### Log Producer
- Captures logs from the API server
- Categorizes logs by type (request, error, performance)
- Sends logs to appropriate Kafka topics using Spring Kafka

### Kafka Message Broker
- Decouples log generation from processing
- Provides buffering for high-volume logging
- Enables multiple consumers for the same log data

### Log Consumer
- Processes logs from Kafka topics
- Converts logs to Prometheus metrics with Micrometer
- Sends log data to Loki for storage

### Monitoring Stack
- Prometheus: Time-series database for metrics
- Loki: Log aggregation system
- Grafana: Visualization and alerting platform

## Dashboards

The platform includes Grafana dashboards for:
1. **Request Count per Endpoint**: Track the number of requests to each API endpoint
2. **Response Time Trends**: Monitor response time patterns over time
3. **Most Frequent Errors**: Identify recurring error patterns
4. **Real-Time Logs**: View live log stream for immediate debugging

## Installation

### Prerequisites
- Docker and Docker Compose
- At least 4GB of RAM available for Docker

### Setup Instructions

1. Clone the repository:
```bash
https://github.com/Art1cD3vil/log-analytics-platform.git
cd log-analytics-platform
```

2. Start all services using Docker Compose:
```bash
docker-compose up --build -d
```

3. Access the interfaces:
   - API: http://localhost:3001
   - Grafana: http://localhost:3000 (login with admin/admin)
   - Prometheus: http://localhost:9090
   - Kafka UI: http://localhost:8080

## Java Development

The application uses Java 21 and Gradle.

Build and run all tests:

```bash
./gradlew.bat test
```

Run an individual service:

```bash
./gradlew.bat :api-server:bootRun
./gradlew.bat :log-producer:bootRun
./gradlew.bat :log-consumer:bootRun
./gradlew.bat :load-generator:bootRun
```

### Project Structure
```
log-analytics-platform/
├── api-server/          # REST API implementation
├── log-producer/        # Sends logs to Kafka
├── log-consumer/        # Processes logs from Kafka
├── load-generator/      # Simulates API workload
├── config/
│   ├── grafana/         # Grafana dashboards and data sources
│   ├── prometheus/      # Prometheus configuration
│   └── loki/            # Loki configuration
├── scripts/             # Utility scripts
└── docker-compose.yml   # Docker Compose configuration
```

### Adding New Endpoints

To add new API endpoints, modify `ApiController.java` in `api-server/src/main/java/com/loganalytics/api/controller/`.

### Customizing Dashboards

Grafana dashboards can be modified through the UI at http://localhost:3000 or by editing the JSON files in the `config/grafana/provisioning/dashboards/json/` directory.

## Technology Stack

- **Backend**: Java 21, Spring Boot 3
- **Messaging Client**: Spring Kafka
- **Messaging**: Apache Kafka
- **Metrics**: Micrometer, Prometheus
- **Logging**: Loki
- **Visualization**: Grafana
- **Build**: Gradle
- **Containerization**: Docker and Docker Compose

## License

This project is licensed under the MIT License - see the LICENSE file for details.
