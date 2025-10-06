const express = require('express');
const { Kafka } = require('kafkajs');
const winston = require('winston');
const expressWinston = require('express-winston');

const app = express();
const PORT = process.env.PORT || 3002;

// Kafka configuration
const kafka = new Kafka({
  clientId: 'log-producer',
  brokers: [process.env.KAFKA_BROKER || 'localhost:9092'],
});

const producer = kafka.producer();

// Middleware
app.use(express.json());

// Winston logger
const logger = winston.createLogger({
  level: 'info',
  format: winston.format.combine(
    winston.format.timestamp(),
    winston.format.json()
  ),
  defaultMeta: { service: 'log-producer' },
  transports: [
    new winston.transports.Console()
  ]
});

// Connect to Kafka when the app starts
(async () => {
  try {
    await producer.connect();
    logger.info('Connected to Kafka');
  } catch (error) {
    logger.error('Failed to connect to Kafka', { error });
    process.exit(1);
  }
})();

// Route to receive logs from the API server
app.post('/logs', async (req, res) => {
  try {
    const { type, data } = req.body;
    
    if (!type || !data) {
      return res.status(400).json({ error: 'Missing required fields' });
    }
    
    // Determine which topic to send to based on the log type
    let topic;
    if (type === 'error') {
      topic = 'error-logs';
    } else if (type === 'performance') {
      topic = 'performance-logs';
    } else {
      topic = 'request-logs';
    }
    
    // Send to Kafka
    await producer.send({
      topic,
      messages: [{ value: JSON.stringify(data) }],
    });
    
    logger.info(`Log sent to Kafka topic: ${topic}`);
    res.status(200).json({ status: 'success' });
    
  } catch (error) {
    logger.error('Error sending log to Kafka', { error });
    res.status(500).json({ error: 'Failed to process log' });
  }
});

// Start server
app.listen(PORT, () => {
  logger.info(`Log producer running on port ${PORT}`);
});

// Handle clean shutdown
const gracefulShutdown = async () => {
  logger.info('Shutting down gracefully...');
  await producer.disconnect();
  process.exit(0);
};

process.on('SIGINT', gracefulShutdown);
process.on('SIGTERM', gracefulShutdown);