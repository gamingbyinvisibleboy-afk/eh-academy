const request = require('supertest');

// Lightweight test — checks auth endpoint is reachable with correct shape
describe('Auth Service', () => {
  let app;

  beforeAll(() => {
    process.env.JWT_SECRET = 'test-secret';
    process.env.DATABASE_URL = process.env.TEST_DATABASE_URL || 'postgresql://test:test@localhost:5432/ehacademy_test';
    app = require('../index');
  });

  it('POST /v1/auth/anonymous returns 200 with token', async () => {
    const res = await request(app)
      .post('/v1/auth/anonymous')
      .send({ deviceUuid: 'test-device-uuid-12345' });
    expect(res.status).toBe(200);
    expect(res.body).toHaveProperty('token');
    expect(res.body).toHaveProperty('userId');
  });

  it('GET /health returns ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
    expect(res.body.status).toBe('ok');
  });
});
