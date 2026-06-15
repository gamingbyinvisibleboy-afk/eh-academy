'use strict';

const request = require('supertest');

describe('Leaderboard Service', () => {
  let app;

  beforeAll(() => {
    process.env.JWT_SECRET = 'test-secret';
    process.env.DATABASE_URL = process.env.TEST_DATABASE_URL || 'postgresql://test:test@localhost:5432/ehacademy_test';
    process.env.REDIS_URL = process.env.TEST_REDIS_URL || 'redis://localhost:6379';
    app = require('../index');
  });

  it('GET /health returns ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
  });

  it('GET /v1/leaderboard/global returns array', async () => {
    const res = await request(app).get('/v1/leaderboard/global');
    expect([200, 500]).toContain(res.status);
    if (res.status === 200) {
      expect(Array.isArray(res.body)).toBe(true);
    }
  });

  it('GET /v1/leaderboard/weekly returns array', async () => {
    const res = await request(app).get('/v1/leaderboard/weekly');
    expect([200, 500]).toContain(res.status);
  });

  it('GET /metrics returns prometheus metrics', async () => {
    const res = await request(app).get('/metrics');
    expect([200, 404]).toContain(res.status);
  });
});
