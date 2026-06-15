// Soak test — runs for 30 minutes to detect memory leaks and connection pool exhaustion
import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URL, STAGES_SOAK, THRESHOLDS } from '../config.js';

export const options = {
  stages: STAGES_SOAK,
  thresholds: THRESHOLDS,
};

const ENDPOINTS = [
  '/v1/leaderboard/global',
  '/v1/leaderboard/weekly',
];

export default function () {
  const url = BASE_URL + ENDPOINTS[__ITER % ENDPOINTS.length];
  const res = http.get(url);
  check(res, {
    'status < 500': (r) => r.status < 500,
    '< 1s':         (r) => r.timings.duration < 1000,
  });
  sleep(Math.random() * 2 + 1);
}
