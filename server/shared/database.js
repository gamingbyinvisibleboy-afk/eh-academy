'use strict';

const { Pool } = require('pg');

// Write pool → primary via PgBouncer (connection pooling)
const writePool = new Pool({
  connectionString: process.env.USE_PGBOUNCER === 'true'
    ? `postgresql://${process.env.POSTGRESQL_USERNAME}:${process.env.POSTGRESQL_PASSWORD}@${process.env.PGBOUNCER_HOST || 'pgbouncer-service'}:5432/${process.env.POSTGRESQL_DATABASE}`
    : process.env.DATABASE_URL,
  max: 20,
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 2000,
});

// Read pool → streaming replica (eventual consistency, ~10ms lag)
const readPool = process.env.POSTGRES_REPLICA_HOST
  ? new Pool({
      host: process.env.POSTGRES_REPLICA_HOST,
      port: parseInt(process.env.POSTGRES_REPLICA_PORT || '5432', 10),
      database: process.env.POSTGRESQL_DATABASE || process.env.POSTGRES_DB,
      user: 'ehacademy',
      password: process.env.POSTGRESQL_PASSWORD || process.env.POSTGRES_PASSWORD,
      max: 30,
      idleTimeoutMillis: 30000,
    })
  : writePool; // Fallback to primary if no replica configured

module.exports = { writePool, readPool };
