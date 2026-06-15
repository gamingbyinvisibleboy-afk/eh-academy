'use strict';

const request = require('supertest');

describe('Config Service', () => {
  let app;

  beforeAll(() => {
    app = require('../index');
  });

  it('GET /health returns ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
    expect(res.body.status).toBe('ok');
  });

  it('GET /v1/config returns remote config JSON', async () => {
    const res = await request(app).get('/v1/config');
    expect(res.status).toBe(200);
    expect(res.body).toHaveProperty('maxHearts');
    expect(res.body).toHaveProperty('xpPerLesson');
    expect(res.body).toHaveProperty('features');
  });

  it('Remote config has correct defaults', async () => {
    const res = await request(app).get('/v1/config');
    expect(res.body.maxHearts).toBe(5);
    expect(typeof res.body.xpPerLesson).toBe('number');
  });
});
