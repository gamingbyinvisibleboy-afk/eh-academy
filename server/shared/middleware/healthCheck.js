'use strict';

const os = require('os');
const process = require('process');

let startTime = Date.now();

function healthCheck(req, res) {
  const uptime = Math.floor((Date.now() - startTime) / 1000);
  res.status(200).json({
    status: 'ok',
    uptime,
    pid: process.pid,
    memory: process.memoryUsage(),
    hostname: os.hostname(),
    timestamp: new Date().toISOString(),
  });
}

module.exports = { healthCheck };
