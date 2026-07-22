const http = require('http');

const GATEWAY_URL = '127.0.0.1';
const GATEWAY_PORT = 8080;

function httpRequest(options, postData = null) {
  return new Promise((resolve) => {
    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => (data += chunk));
      res.on('end', () => {
        let json = null;
        try { json = JSON.parse(data); } catch (e) {}
        resolve({ statusCode: res.statusCode, headers: res.headers, body: json || data });
      });
    });
    req.on('error', (err) => resolve({ statusCode: 500, error: err.message }));
    if (postData) {
      req.write(typeof postData === 'object' ? JSON.stringify(postData) : postData);
    }
    req.end();
  });
}

// Stats counter
const stats = {
  total: 0,
  s2xx: 0,
  s4xx: 0,
  s5xx: 0,
  byEndpoint: {}
};

function recordStat(name, statusCode) {
  stats.total++;
  if (statusCode >= 200 && statusCode < 300) stats.s2xx++;
  else if (statusCode >= 400 && statusCode < 500) stats.s4xx++;
  else stats.s5xx++;

  if (!stats.byEndpoint[name]) stats.byEndpoint[name] = { s2xx: 0, s4xx: 0, s5xx: 0 };
  if (statusCode >= 200 && statusCode < 300) stats.byEndpoint[name].s2xx++;
  else if (statusCode >= 400 && statusCode < 500) stats.byEndpoint[name].s4xx++;
  else stats.byEndpoint[name].s5xx++;
}

// State storage
let authToken = '';
let createdCategoryId = '';
let createdProductId = '';

// SCENARIO 1: Success Flow - Complete E-Commerce Cycle
async function scenarioSuccessE2E() {
  const email = `user_${Math.random().toString(36).substring(7)}@test.com`;
  
  // 1. Register User
  const reg = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/auth/register', method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email, password: 'Password123!', fullName: 'Test User' });
  recordStat('1. Register User (200 OK)', reg.statusCode);
  if (reg.body && reg.body.accessToken) authToken = reg.body.accessToken;

  // 2. Login User
  const login = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/auth/login', method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email, password: 'Password123!' });
  recordStat('2. Login User (200 OK)', login.statusCode);

  // 3. Create Category (Admin/Public)
  const cat = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/categories', method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${authToken}` }
  }, { name: `Electronics_${Math.random().toString(36).substring(7)}`, description: 'Tech gadgets' });
  recordStat('3. Create Category (201 Created)', cat.statusCode);
  if (cat.body && cat.body.id) createdCategoryId = cat.body.id;

  // 4. Create Product
  const prod = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/products', method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${authToken}` }
  }, {
    name: 'Wireless Mouse', description: 'Ergonomic mouse', price: 49.99,
    categoryId: createdCategoryId || '00000000-0000-0000-0000-000000000001', imageUrl: 'http://example.com/mouse.jpg'
  });
  recordStat('4. Create Product (201 Created)', prod.statusCode);
  if (prod.body && prod.body.id) createdProductId = prod.body.id;

  // 5. List Products & Search
  const list = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/products', method: 'GET'
  });
  recordStat('5. List Products (200 OK)', list.statusCode);

  // 6. Set Stock in Inventory
  if (createdProductId) {
    const stock = await httpRequest({
      hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/inventory/set', method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${authToken}` }
    }, { productId: createdProductId, availableQuantity: 100 });
    recordStat('6. Set Stock (200 OK)', stock.statusCode);

    // 7. Add to Cart
    const cart = await httpRequest({
      hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/cart/items', method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${authToken}` }
    }, { productId: createdProductId, quantity: 2 });
    recordStat('7. Add to Cart (200 OK)', cart.statusCode);

    // 8. View Cart
    const getCart = await httpRequest({
      hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/cart', method: 'GET',
      headers: { Authorization: `Bearer ${authToken}` }
    });
    recordStat('8. View Cart (200 OK)', getCart.statusCode);
  }
}

// SCENARIO 2: Auth Failures & Security Checks
async function scenarioAuthFailures() {
  // 1. Unauthenticated request to protected route (401 Unauthorized)
  const noToken = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/cart', method: 'GET'
  });
  recordStat('9. Missing Token (401 Unauthorized)', noToken.statusCode);

  // 2. Invalid JWT Token (401 Unauthorized)
  const badToken = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/cart', method: 'GET',
    headers: { Authorization: 'Bearer invalid_garbage_token_12345' }
  });
  recordStat('10. Invalid Token (401 Unauthorized)', badToken.statusCode);

  // 3. Login with wrong password (401 / 400 Bad Credentials)
  const wrongPass = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/auth/login', method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'nonexistent@test.com', password: 'WrongPassword!' });
  recordStat('11. Wrong Password (401/400 Error)', wrongPass.statusCode);
}

// SCENARIO 3: Validation Errors (400 Bad Request)
async function scenarioValidationErrors() {
  // 1. Invalid Email Format on Register
  const badEmail = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/auth/register', method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'not-an-email', password: '123', fullName: '' });
  recordStat('12. Bad Register Validation (400 Bad Request)', badEmail.statusCode);

  // 2. Negative Product Price
  const badPrice = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/products', method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${authToken}` }
  }, { name: '', description: '', price: -100.0, categoryId: 'invalid-uuid' });
  recordStat('13. Negative Price Validation (400 Bad Request)', badPrice.statusCode);
}

// SCENARIO 4: Resource Not Found (404 Not Found)
async function scenarioNotFoundErrors() {
  // 1. Non-existent Product Detail
  const randomUuid = '00000000-0000-0000-0000-999999999999';
  const noProd = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: `/api/v1/products/${randomUuid}`, method: 'GET'
  });
  recordStat('14. Product Not Found (404 Not Found)', noProd.statusCode);

  // 2. Non-existent Route
  const noRoute = await httpRequest({
    hostname: GATEWAY_URL, port: GATEWAY_PORT, path: '/api/v1/nonexistent-service-path', method: 'GET'
  });
  recordStat('15. Unknown Route (404 Not Found)', noRoute.statusCode);
}

// MAIN RUNNER
async function main() {
  const durationSec = parseInt(process.argv[2]) || 30; // Default 30s run
  console.log('================================================================');
  console.log(`🔥 FULL PRODUCTION MONITORING TEST SUITE`);
  console.log(`⏱️ Running test simulation for ${durationSec} seconds...`);
  console.log('================================================================\n');

  const endTime = Date.now() + durationSec * 1000;
  let cycleCount = 0;

  while (Date.now() < endTime) {
    cycleCount++;
    await Promise.all([
      scenarioSuccessE2E(),
      scenarioAuthFailures(),
      scenarioValidationErrors(),
      scenarioNotFoundErrors()
    ]);
    await new Promise((r) => setTimeout(r, 100)); // Small delay between batch simulation
  }

  console.log('================================================================');
  console.log(`📊 SIMULATION COMPLETE (Executed ${cycleCount} test cycles)`);
  console.log(`TOTAL REQUESTS SENT: ${stats.total}`);
  console.log(`   - 🟢 2xx Success:  ${stats.s2xx} (${((stats.s2xx/stats.total)*100).toFixed(1)}%)`);
  console.log(`   - 🟡 4xx Client Err: ${stats.s4xx} (${((stats.s4xx/stats.total)*100).toFixed(1)}%)`);
  console.log(`   - 🔴 5xx Server Err: ${stats.s5xx} (${((stats.s5xx/stats.total)*100).toFixed(1)}%)`);
  console.log('----------------------------------------------------------------');
  console.log('Breakdown by API Scenarios:');
  for (const [name, s] of Object.entries(stats.byEndpoint)) {
    console.log(`  * ${name.padEnd(45)} -> 2xx: ${s.s2xx} | 4xx: ${s.s4xx} | 5xx: ${s.s5xx}`);
  }
  console.log('================================================================');
  console.log('👉 Open Grafana Dashboard (http://localhost:3000/d/ecommerce-prod-dashboard) to see metrics & status codes!');
}

main().catch(console.error);
