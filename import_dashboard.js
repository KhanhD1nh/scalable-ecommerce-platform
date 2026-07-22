const fs = require('fs');
const http = require('http');

const dashboardJson = JSON.parse(fs.readFileSync('d:/java/scalable-ecommerce-platform/infra/grafana/dashboards/spring-boot-observability.json', 'utf8'));
const payload = JSON.stringify({ dashboard: dashboardJson, overwrite: true });

const req = http.request(
  {
    hostname: 'localhost',
    port: 3000,
    path: '/api/dashboards/db',
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Content-Length': Buffer.byteLength(payload),
      'Authorization': 'Basic ' + Buffer.from('admin:admin').toString('base64')
    }
  },
  (res) => {
    let data = '';
    res.on('data', (c) => (data += c));
    res.on('end', () => console.log('Import Response:', res.statusCode, data));
  }
);

req.on('error', console.error);
req.write(payload);
req.end();
