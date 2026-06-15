import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URL, THRESHOLDS, STAGES_RAMP } from '../config.js';
import { Rate, Trend } from 'k6/metrics';

const authErrors = new Rate('auth_errors');
const tokenLatency = new Trend('token_latency_ms');

export const options = {
  stages: STAGES_RAMP,
  thresholds: {
    ...THRESHOLDS,
    auth_errors:      ['rate<0.005'],
    token_latency_ms: ['p(95)<200'],
  },
};

export default function () {
  const deviceUuid = `load-test-${__VU}-${__ITER}`;

  const start = Date.now();
  const res = http.post(
    `${BASE_URL}/v1/auth/anonymous`,
    JSON.stringify({ deviceUuid }),
    { headers: { 'Content-Type': 'application/json' } }
  );
  tokenLatency.add(Date.now() - start);

  const ok = check(res, {
    'status is 200':          (r) => r.status === 200,
    'token present':          (r) => r.json('token') !== undefined,
    'userId present':         (r) => r.json('userId') !== undefined,
    'response < 200ms':       (r) => r.timings.duration < 200,
  });

  authErrors.add(!ok);
  sleep(Math.random() * 2 + 1);
}
