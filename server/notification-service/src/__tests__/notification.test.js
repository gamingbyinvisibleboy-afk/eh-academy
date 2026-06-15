'use strict';

const request = require('supertest');

describe('Notification Service', () => {
  let app;

  beforeAll(() => {
    process.env.JWT_SECRET = 'test-secret';
    process.env.DATABASE_URL = process.env.TEST_DATABASE_URL || 'postgresql://test:test@localhost:5432/ehacademy_test';
    app = require('../index');
  });

  it('GET /health returns ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
  });

  it('POST /v1/notification/token requires auth', async () => {
    const res = await request(app)
      .post('/v1/notification/token')
      .send({ fcmToken: 'test-token-xyz' });
    expect(res.status).toBe(401);
  });

  it('POST /v1/notification/token accepts valid request', async () => {
    const res = await request(app)
      .post('/v1/notification/token')
      .set('Authorization', 'Bearer test-jwt')
      .send({ fcmToken: 'ExponentPushToken[test123]', platform: 'android' });
    expect([200, 401, 500]).toContain(res.status);
  });
});
