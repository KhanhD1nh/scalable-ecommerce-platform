const http = require('http');

const endpoints = [
  '/actuator/health',
  '/api/v1/auth/register',
  '/api/v1/products',
  '/api/v1/categories',
  '/api/v1/inventory/set'
];

async function sendRequest(path) {
  return new Promise((resolve) => {
    const req = http.request(
      {
        hostname: '127.0.0.1',
        port: 8080,
        path: path,
        method: path.includes('register') || path.includes('set') ? 'POST' : 'GET',
        headers: { 'Content-Type': 'application/json' }
      },
      (res) => {
        res.on('data', () => {});
        res.on('end', resolve);
      }
    );
    req.on('error', resolve);

    if (path.includes('register')) {
      req.write(JSON.stringify({ email: `test_${Date.now()}@test.com`, password: 'Password123!', fullName: 'Test User' }));
    }
    req.end();
  });
}

async function runTraffic() {
  console.log('🚀 Generating continuous live traffic to API Gateway (http://localhost:8080)...');
  const endTime = Date.now() + 60000; // Run for 60 seconds

  let reqCount = 0;
  while (Date.now() < endTime) {
    const promises = [];
    for (let i = 0; i < 20; i++) {
      const ep = endpoints[Math.floor(Math.random() * endpoints.length)];
      promises.push(sendRequest(ep));
      reqCount++;
    }
    await Promise.all(promises);
    await new Promise((r) => setTimeout(r, 200)); // 200ms delay between bursts
  }
  console.log(`✅ Traffic generation complete! Total requests sent: ${reqCount}`);
}

runTraffic().catch(console.error);
