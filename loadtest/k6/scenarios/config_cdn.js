import http from 'k6/http';
import { check, sleep } from 'k6';
import { CONFIG_URL, CONTENT_URL, STAGES_RAMP } from '../config.js';

// Config + content endpoints should be near-instant (Cloudflare edge cached)
export const options = {
  stages: STAGES_RAMP,
  thresholds: {
    http_req_duration: ['p(95)<100', 'p(99)<300'],  // CDN cache hit < 100ms
    http_req_failed:   ['rate<0.001'],               // < 0.1% — near-zero from CDN
  },
};

export default function () {
  const configRes = http.get(`${CONFIG_URL}/v1/config`);
  check(configRes, {
    'config 200':         (r) => r.status === 200,
    'config < 100ms':     (r) => r.timings.duration < 100,
    'has maxHearts':      (r) => r.json('maxHearts') !== undefined,
  });

  const contentRes = http.get(`${CONTENT_URL}/v1/content/drills/pentest`);
  check(contentRes, {
    'content 200 or 404': (r) => [200, 404].includes(r.status),
    'content < 150ms':    (r) => r.timings.duration < 150,
  });

  sleep(Math.random() * 0.5);
}
