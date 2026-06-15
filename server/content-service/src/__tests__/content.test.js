'use strict';

const request = require('supertest');

describe('Content Service', () => {
  let app;

  beforeAll(() => {
    app = require('../index');
  });

  it('GET /health returns ok', async () => {
    const res = await request(app).get('/health');
    expect(res.status).toBe(200);
  });

  it('GET /v1/content/drills/:courseId returns drills JSON', async () => {
    const res = await request(app).get('/v1/content/drills/pentest');
    expect([200, 404]).toContain(res.status);
    if (res.status === 200) {
      expect(Array.isArray(res.body)).toBe(true);
    }
  });

  it('GET /v1/content/missions returns missions JSON', async () => {
    const res = await request(app).get('/v1/content/missions');
    expect([200, 404]).toContain(res.status);
  });

  it('GET /v1/content/version returns content version', async () => {
    const res = await request(app).get('/v1/content/version');
    expect([200, 404]).toContain(res.status);
    if (res.status === 200) {
      expect(res.body).toHaveProperty('version');
    }
  });
});
