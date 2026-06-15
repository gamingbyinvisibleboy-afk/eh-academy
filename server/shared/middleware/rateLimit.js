const rateLimit = require('express-rate-limit');

exports.standard = rateLimit({
    windowMs: parseInt(process.env.RATE_LIMIT_WINDOW_MS || '60000'),
    max: parseInt(process.env.RATE_LIMIT_MAX_REQUESTS || '100'),
    standardHeaders: true,
    message: { error: 'Too many requests, please slow down.' },
});

exports.strict = rateLimit({
    windowMs: 60_000,
    max: 10,  // for auth endpoints
    standardHeaders: true,
    message: { error: 'Too many attempts.' },
});
