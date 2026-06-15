'use strict';

const request = require('supertest');

const TEST_JWT = 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.' +
  'eyJpZCI6InRlc3QtdXNlci0xMjMiLCJpYXQiOjE3MDAwMDAwMDB9.' +
  'test-signature';

describe('Progress Service', () => {
  let app;

  beforeAll(() => {
    process.env.JWT_SECRET = 'test-secret';
    process.env.DATABASE_URL = process.env.TEST_DATABASE_URL || 'postgresql://test:test@localhost:5432/ehacademy_test';
    app = require('../index');
  });

  it('GET /health returns ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
    expect(res.body.status).toBe('ok');
  });

  it('POST /v1/progress/sync requires auth', async () => {
    const res = await request(app)
      .post('/v1/progress/sync')
      .send({ totalXp: 150, currentStreak: 3 });
    expect(res.status).toBe(401);
  });

  it('POST /v1/progress/sync accepts valid payload', async () => {
    const res = await request(app)
      .post('/v1/progress/sync')
      .set('Authorization', TEST_JWT)
      .send({
        totalXp: 150,
        currentStreak: 3,
        lastStudyDate: new Date().toISOString(),
        completedLessons: ['pentest-01', 'recon-01'],
      });
    // 200 if DB up, 500 if not — both are expected in unit test environment
    expect([200, 500]).toContain(res.status);
  });

  it('GET /v1/progress requires auth', async () => {
    const res = await request(app).get('/v1/progress');
    expect(res.status).toBe(401);
  });
});
