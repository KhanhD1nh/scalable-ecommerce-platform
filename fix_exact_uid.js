const fs = require('fs');
const http = require('http');

const dashPath = 'd:/java/scalable-ecommerce-platform/infra/grafana/dashboards/spring-boot-observability.json';
let dashJson = JSON.parse(fs.readFileSync(dashPath, 'utf8'));

// Exact Grafana Datasource UID
const exactUid = 'df53a860-a661-4495-9a95-6ae601b3400e';

dashJson.panels.forEach((p) => {
  if (p.type !== 'row') {
    p.datasource = { type: 'prometheus', uid: exactUid };
  }
});

const payload = JSON.stringify({ dashboard: dashJson, overwrite: true });
fs.writeFileSync(dashPath, JSON.stringify(dashJson, null, 2));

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
    res.on('end', () => console.log('Exact UID Import Result:', res.statusCode, data));
  }
);

req.on('error', console.error);
req.write(payload);
req.end();
