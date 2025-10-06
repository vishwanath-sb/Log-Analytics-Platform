# Log Analytics Platform

A comprehensive real-time logging and monitoring system for API services using Kafka, Prometheus, Loki, and Grafana.

## Project Overview

This project implements a full-featured log analytics platform that collects, processes, and visualizes API log data in real-time. The system includes:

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
- Express.js-based REST API with multiple endpoints
- Simulated response times and error rates
- Custom logging middleware

### Log Producer
- Captures logs from the API server
- Categorizes logs by type (request, error, performance)
- Sends logs to appropriate Kafka topics

### Kafka Message Broker
- Decouples log generation from processing
- Provides buffering for high-volume logging
- Enables multiple consumers for the same log data

### Log Consumer
- Processes logs from Kafka topics
- Converts logs to Prometheus metrics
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
docker-compose up -d
```

3. Access the interfaces:
   - API: http://localhost:3001
   - Grafana: http://localhost:3000 (login with admin/admin)
   - Prometheus: http://localhost:9090
   - Kafka UI: http://localhost:8080

## Development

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

To add new API endpoints, modify the `api-server/index.js` file and add your routes.

### Customizing Dashboards

Grafana dashboards can be modified through the UI at http://localhost:3000 or by editing the JSON files in the `config/grafana/provisioning/dashboards/json/` directory.

## Technology Stack

- **Backend**: Node.js, Express
- **Messaging**: Apache Kafka
- **Databases**: Prometheus, Loki
- **Visualization**: Grafana
- **Containerization**: Docker

## License

This project is licensed under the MIT License - see the LICENSE file for details.
