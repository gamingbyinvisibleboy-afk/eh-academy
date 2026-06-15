# Load Testing — EH Academy

Uses [k6](https://k6.io) for load, spike, and soak testing.

## Install k6
```bash
# macOS
brew install k6

# Linux
sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg \
  --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D69
echo "deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main" \
  | sudo tee /etc/apt/sources.list.d/k6.list
sudo apt-get update && sudo apt-get install k6
```

## Run all scenarios
```bash
BASE_URL=https://api.ehacademy.app ./loadtest/k6/run_all.sh
```

## Run individual scenarios
```bash
k6 run -e BASE_URL=http://localhost:3000 loadtest/k6/scenarios/auth.js
k6 run -e BASE_URL=http://localhost:3000 loadtest/k6/scenarios/leaderboard.js
k6 run -e BASE_URL=http://localhost:3000 loadtest/k6/scenarios/spike_test.js
k6 run -e BASE_URL=http://localhost:3000 loadtest/k6/scenarios/soak_test.js
```

## Scenarios

| Scenario | VUs | Duration | Purpose |
|---|---|---|---|
| `auth.js` | ramp 50→1000 | ~3m | Anonymous auth throughput |
| `progress_sync.js` | ramp 50→1000 | ~3m | Write path under load |
| `leaderboard.js` | ramp 50→1000 | ~3m | Read path + Redis cache |
| `config_cdn.js` | ramp 50→1000 | ~3m | CDN cache hit rate |
| `spike_test.js` | spike to 5000 | ~2m | Viral traffic burst |
| `soak_test.js` | hold 200 | 34m | Memory leak / connection pool |

## Thresholds (fail criteria)

- p95 response time < 500ms  
- p99 response time < 1000ms  
- Error rate < 1%  
- Throughput > 100 req/s  
- Config/CDN p95 < 100ms (Cloudflare edge)
