const axios = require('axios');

const API_URL = process.env.API_URL || 'http://api-server:3001';
const REQUEST_INTERVAL_MS = parseInt(process.env.REQUEST_INTERVAL_MS) || 500;

const endpoints = [
  { method: 'get', path: '/api/users', weight: 10 },
  { method: 'get', path: '/api/products', weight: 8 },
  { method: 'post', path: '/api/orders', weight: 5 },
  { method: 'get', path: '/api/customers/1', weight: 6 },
  { method: 'get', path: '/api/customers/2', weight: 4 },
  { method: 'get', path: '/api/customers/3', weight: 3 },
  { method: 'get', path: '/api/analytics', weight: 2 },
];

// Total weight sum
const totalWeight = endpoints.reduce((sum, endpoint) => sum + endpoint.weight, 0);

// Function to select a random endpoint based on weights
function selectRandomEndpoint() {
  const random = Math.random() * totalWeight;
  let weightSum = 0;
  
  for (const endpoint of endpoints) {
    weightSum += endpoint.weight;
    if (random <= weightSum) {
      return endpoint;
    }
  }
  
  return endpoints[0]; // Fallback
}

// Function to send a request to a randomly selected endpoint
async function sendRandomRequest() {
  const endpoint = selectRandomEndpoint();
  const url = `${API_URL}${endpoint.path}`;
  
  try {
    console.log(`Sending ${endpoint.method.toUpperCase()} request to ${url}`);
    
    if (endpoint.method === 'get') {
      await axios.get(url);
    } else if (endpoint.method === 'post') {
      await axios.post(url, { data: 'sample data' });
    }
    
    console.log(`Request to ${url} completed successfully`);
  } catch (error) {
    console.log(`Request to ${url} failed: ${error.message}`);
  }
}

// Start sending requests at regular intervals
console.log(`Starting load generator, sending requests every ${REQUEST_INTERVAL_MS}ms`);
setInterval(sendRandomRequest, REQUEST_INTERVAL_MS);