const express = require('express');
const morgan = require('morgan');
const cors = require('cors');
const axios = require('axios');

const app = express();
const PORT = process.env.PORT || 3001;
const LOG_PRODUCER_URL = process.env.LOG_PRODUCER_URL || 'http://log-producer:3002/logs';

// Middleware
app.use(cors());
app.use(express.json());

// Custom logging middleware
app.use((req, res, next) => {
  const start = Date.now();
  
  // Log when the request finishes
  res.on('finish', () => {
    const logData = {
      method: req.method,
      path: req.path,
      statusCode: res.statusCode,
      responseTime: Date.now() - start,
      timestamp: new Date().toISOString(),
      userAgent: req.get('user-agent') || '',
      ip: req.ip
    };
    
    // Determine log type based on status code
    let logType = 'request';
    if (res.statusCode >= 400) {
      logType = 'error';
    }
    
    // Send log to the log producer
    axios.post(LOG_PRODUCER_URL, {
      type: logType,
      data: logData
    }).catch(err => {
      console.error('Failed to send log to producer:', err.message);
    });
    
    // Also log locally for debugging
    console.log(JSON.stringify(logData));
  });
  
  next();
});

// Routes
app.get('/api/users', (req, res) => {
  // Simulate random response time between 10-100ms
  setTimeout(() => {
    res.json({ users: ['John', 'Jane', 'Bob'] });
  }, Math.floor(Math.random() * 90) + 10);
});

app.get('/api/products', (req, res) => {
  // Simulate random response time between 20-200ms
  setTimeout(() => {
    res.json({ 
      products: [
        { id: 1, name: 'Laptop', price: 999 },
        { id: 2, name: 'Phone', price: 699 },
        { id: 3, name: 'Tablet', price: 399 },
        { id: 4, name: 'Headphones', price: 149 }
      ] 
    });
  }, Math.floor(Math.random() * 180) + 20);
});

app.post('/api/orders', (req, res) => {
  // Simulate random response time between 50-300ms
  setTimeout(() => {
    // Sometimes return an error (about 10% of the time)
    if (Math.random() < 0.1) {
      return res.status(500).json({ error: 'Internal server error', message: 'Order processing failed' });
    }
    res.status(201).json({ 
      order: { 
        id: Math.floor(Math.random() * 1000),
        status: 'created',
        timestamp: new Date().toISOString()
      } 
    });
  }, Math.floor(Math.random() * 250) + 50);
});

app.get('/api/customers/:id', (req, res) => {
  // Simulate random response time between 30-150ms
  setTimeout(() => {
    // Sometimes return a 404 (about 20% of the time)
    if (Math.random() < 0.2) {
      return res.status(404).json({ error: 'Customer not found', message: `No customer with ID ${req.params.id}` });
    }
    res.json({ 
      customer: { 
        id: req.params.id, 
        name: `Customer ${req.params.id}`,
        email: `customer${req.params.id}@example.com`,
        joinDate: new Date().toISOString()
      } 
    });
  }, Math.floor(Math.random() * 120) + 30);
});

app.get('/api/analytics', (req, res) => {
  // This endpoint is slow - 500-1500ms
  setTimeout(() => {
    res.json({ 
      analytics: { 
        visitors: Math.floor(Math.random() * 1000),
        pageviews: Math.floor(Math.random() * 5000),
        bounceRate: Math.random() * 100,
        avgSessionDuration: Math.floor(Math.random() * 300)
      } 
    });
  }, Math.floor(Math.random() * 1000) + 500);
});

app.get('/api/inventory/:productId', (req, res) => {
  setTimeout(() => {
    // Sometimes return a 404 (about 15% of the time)
    if (Math.random() < 0.15) {
      return res.status(404).json({ error: 'Product not found', message: `No product with ID ${req.params.productId}` });
    }
    res.json({
      inventory: {
        productId: req.params.productId,
        quantity: Math.floor(Math.random() * 100),
        warehouse: ['North', 'South', 'East', 'West'][Math.floor(Math.random() * 4)]
      }
    });
  }, Math.floor(Math.random() * 200) + 50);
});

app.post('/api/feedback', (req, res) => {
  setTimeout(() => {
    // Sometimes return a validation error (about 25% of the time)
    if (Math.random() < 0.25) {
      return res.status(400).json({ error: 'Validation error', message: 'Missing required fields' });
    }
    res.status(201).json({
      feedback: {
        id: Math.floor(Math.random() * 1000),
        status: 'received',
        timestamp: new Date().toISOString()
      }
    });
  }, Math.floor(Math.random() * 150) + 50);
});

// Start server
app.listen(PORT, () => {
  console.log(`API server running on port ${PORT}`);
});