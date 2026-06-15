// Spike test — simulates a sudden viral moment (e.g., featured on Reddit/HN)
// Tests whether HPA scales fast enough and no requests are lost
import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URL, STAGES_SPIKE } from '../config.js';
import { Rate } from 'k6/metrics';

const errorRate = new Rate('errors');

export const options = {
  stages: STAGES_SPIKE,
  thresholds: {
    http_req_duration: ['p(95)<2000'],   // More lenient during spike
    errors:            ['rate<0.05'],    // < 5% errors acceptable during spike
  },
};

export default function () {
  const res = http.get(`${BASE_URL}/v1/leaderboard/global`);
  const ok = check(res, {
    'not 5xx': (r) => r.status < 500,
  });
  errorRate.add(!ok);
  sleep(0.1);
}
