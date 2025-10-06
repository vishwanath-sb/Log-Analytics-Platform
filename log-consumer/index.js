const { Kafka } = require('kafkajs');
const prometheus = require('prom-client');

// Enable collection of default metrics
prometheus.collectDefaultMetrics();

const Counter = prometheus.Counter;
const Histogram = prometheus.Histogram;
const register = prometheus.register;
const http = require('http');
const winston = require('winston');
const axios = require('axios');

// Rest of the code is fine...

// Kafka configuration
const kafka = new Kafka({
  clientId: 'log-consumer',
  brokers: [process.env.KAFKA_BROKER || 'localhost:9092'],
});

// Prometheus configuration
const requestCounter = new Counter({
  name: 'http_requests_total',
  help: 'Total number of HTTP requests',
  labelNames: ['method', 'path', 'status'],
});

const responseTimeHistogram = new Histogram({
  name: 'http_response_time_seconds',
  help: 'HTTP response time in seconds',
  labelNames: ['method', 'path'],
  buckets: [0.01, 0.05, 0.1, 0.5, 1, 2, 5],
});

const errorCounter = new Counter({
  name: 'http_errors_total',
  help: 'Total number of HTTP errors',
  labelNames: ['path', 'status'],
});

// Winston logger
const logger = winston.createLogger({
  level: 'info',
  format: winston.format.combine(
    winston.format.timestamp(),
    winston.format.json()
  ),
  defaultMeta: { service: 'log-consumer' },
  transports: [
    new winston.transports.Console()
  ]
});

// Function to send logs to Loki
async function sendToLoki(log) {
  try {
    const lokiUrl = process.env.LOKI_URL || 'http://loki:3100/loki/api/v1/push';
    
    // Format for Loki
    const lokiLog = {
      streams: [
        {
          stream: {
            app: 'api-server',
            level: log.statusCode >= 400 ? 'error' : 'info',
            method: log.method,
            path: log.path,
          },
          values: [
            [
              `${Date.now() * 1000000}`, // Timestamp in nanoseconds
              JSON.stringify(log)
            ]
          ]
        }
      ]
    };
    
    await axios.post(lokiUrl, lokiLog);
  } catch (error) {
    logger.error('Failed to send log to Loki', { error: error.message });
  }
}

// Start the consumer
async function startConsumer() {
  const consumer = kafka.consumer({ groupId: 'log-consumer-group' });
  
  try {
    await consumer.connect();
    logger.info('Connected to Kafka');
    
    // Subscribe to all log topics
    await consumer.subscribe({ topic: 'request-logs', fromBeginning: true });
    await consumer.subscribe({ topic: 'error-logs', fromBeginning: true });
    await consumer.subscribe({ topic: 'performance-logs', fromBeginning: true });
    
    await consumer.run({
      eachMessage: async ({ topic, partition, message }) => {
        try {
          const log = JSON.parse(message.value.toString());
          logger.info(`Received log from topic ${topic}`, { log });
          
          // Update Prometheus metrics
          requestCounter.inc({
            method: log.method,
            path: log.path,
            status: log.statusCode
          });
          
          responseTimeHistogram.observe(
            { method: log.method, path: log.path },
            log.responseTime / 1000 // Convert ms to seconds
          );
          
          if (log.statusCode >= 400) {
            errorCounter.inc({
              path: log.path,
              status: log.statusCode
            });
          }
          
          // Send to Loki
          await sendToLoki(log);
          
        } catch (error) {
          logger.error('Error processing message', { error: error.message });
        }
      },
    });
  } catch (error) {
    logger.error('Consumer error', { error: error.message });
    process.exit(1);
  }
}

// Start Prometheus metrics server
const server = http.createServer(async (req, res) => {
  if (req.url === '/metrics') {
    // Return all metrics the Prometheus way
    res.setHeader('Content-Type', register.contentType);
    res.end(await register.metrics());
  } else {
    res.statusCode = 404;
    res.end('Not found');
  }
});

const PORT = process.env.PORT || 3003;
server.listen(PORT, () => {
  logger.info(`Metrics server listening on port ${PORT}`);
});

// Start the consumer
startConsumer().catch(error => {
  logger.error('Failed to start consumer', { error: error.message });
  process.exit(1);
});

// Handle clean shutdown
const gracefulShutdown = async () => {
  logger.info('Shutting down gracefully...');
  server.close();
  process.exit(0);
};

process.on('SIGINT', gracefulShutdown);
process.on('SIGTERM', gracefulShutdown);