import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE_URL, THRESHOLDS, STAGES_RAMP } from '../config.js';

// Leaderboard is the most read-heavy endpoint — simulate heavy traffic
export const options = {
  stages: STAGES_RAMP,
  thresholds: {
    ...THRESHOLDS,
    http_req_duration: ['p(95)<200', 'p(99)<500'],  // stricter — cached
  },
};

export default function () {
  const endpoints = [
    `${BASE_URL}/v1/leaderboard/global`,
    `${BASE_URL}/v1/leaderboard/weekly`,
  ];

  for (const url of endpoints) {
    const res = http.get(url);
    check(res, {
      'status 200':      (r) => r.status === 200,
      'is array':        (r) => Array.isArray(r.json()),
      'response < 200ms':(r) => r.timings.duration < 200,
    });
  }

  sleep(Math.random() + 0.5);
}
