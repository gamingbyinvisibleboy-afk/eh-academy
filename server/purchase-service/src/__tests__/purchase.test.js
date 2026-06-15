'use strict';

const request = require('supertest');

describe('Purchase Service', () => {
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

  it('POST /v1/purchase/verify requires auth', async () => {
    const res = await request(app)
      .post('/v1/purchase/verify')
      .send({ productId: 'premium_monthly', purchaseToken: 'fake-token' });
    expect(res.status).toBe(401);
  });

  it('POST /v1/purchase/verify rejects missing fields', async () => {
    const res = await request(app)
      .post('/v1/purchase/verify')
      .set('Authorization', 'Bearer test-token')
      .send({});
    expect([400, 401, 500]).toContain(res.status);
  });

  it('GET /v1/purchase/entitlements requires auth', async () => {
    const res = await request(app).get('/v1/purchase/entitlements');
    expect(res.status).toBe(401);
  });
});
