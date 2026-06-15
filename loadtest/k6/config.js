// Shared config for all k6 load test scenarios
export const BASE_URL  = __ENV.BASE_URL  || 'https://api.ehacademy.app';
export const CONFIG_URL = __ENV.CONFIG_URL || 'https://config.ehacademy.app';
export const CONTENT_URL = __ENV.CONTENT_URL || 'https://content.ehacademy.app';

// Shared thresholds — fail the test if these are violated
export const THRESHOLDS = {
  http_req_duration: ['p(95)<500', 'p(99)<1000'],
  http_req_failed:   ['rate<0.01'],    // < 1% error rate
  http_reqs:         ['rate>100'],     // > 100 req/s throughput
};

// Simulate realistic user geography distribution
export const STAGES_RAMP = [
  { duration: '30s', target: 50   },  // ramp up
  { duration: '1m',  target: 500  },  // steady state
  { duration: '30s', target: 1000 },  // peak
  { duration: '1m',  target: 1000 },  // hold peak
  { duration: '30s', target: 0    },  // ramp down
];

export const STAGES_SPIKE = [
  { duration: '10s', target: 100  },
  { duration: '5s',  target: 5000 },  // sudden spike (viral moment)
  { duration: '30s', target: 5000 },
  { duration: '10s', target: 100  },
  { duration: '30s', target: 0    },
];

export const STAGES_SOAK = [
  { duration: '2m',  target: 200  },  // ramp up
  { duration: '30m', target: 200  },  // hold for 30 minutes (memory leaks)
  { duration: '2m',  target: 0    },
];
