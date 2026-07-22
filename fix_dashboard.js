const fs = require('fs');
const http = require('http');

const dashPath = 'd:/java/scalable-ecommerce-platform/infra/grafana/dashboards/spring-boot-observability.json';
let dashStr = fs.readFileSync(dashPath, 'utf8');

// Replace Prometheus UID with standard 'prometheus'
dashStr = dashStr.replace(/"uid":\s*"Prometheus"/g, '"uid": "prometheus"');
fs.writeFileSync(dashPath, dashStr);

const dashJson = JSON.parse(dashStr);
const payload = JSON.stringify({ dashboard: dashJson, overwrite: true });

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
    res.on('end', () => console.log('Fixed Dashboard Import Result:', res.statusCode, data));
  }
);

req.on('error', console.error);
req.write(payload);
req.end();
