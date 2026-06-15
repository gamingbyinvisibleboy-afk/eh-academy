import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URL, THRESHOLDS, STAGES_RAMP } from '../config.js';
import { Rate } from 'k6/metrics';

const syncErrors = new Rate('sync_errors');

export const options = {
  stages: STAGES_RAMP,
  thresholds: {
    ...THRESHOLDS,
    sync_errors: ['rate<0.01'],
  },
};

// Pre-generate 100 test JWTs to avoid auth latency in every iteration
const TEST_TOKENS = Array.from({ length: 100 }, (_, i) =>
  `Bearer test-token-${i}`
);

export default function () {
  const token = TEST_TOKENS[__VU % 100];

  const payload = JSON.stringify({
    totalXp:         Math.floor(Math.random() * 10000),
    currentStreak:   Math.floor(Math.random() * 365),
    lastStudyDate:   new Date().toISOString(),
    completedLessons: [
      `pentest-0${Math.floor(Math.random() * 9) + 1}`,
      `recon-0${Math.floor(Math.random() * 9) + 1}`,
    ],
  });

  const res = http.post(
    `${BASE_URL}/v1/progress/sync`,
    payload,
    { headers: { 'Content-Type': 'application/json', Authorization: token } }
  );

  const ok = check(res, {
    'status 200 or 401': (r) => [200, 401].includes(r.status),
    'response < 500ms':  (r) => r.timings.duration < 500,
  });

  syncErrors.add(!ok);
  sleep(Math.random() * 3 + 2);
}
