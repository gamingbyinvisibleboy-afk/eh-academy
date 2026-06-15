# Required GitHub Secrets

## Android Release
| Secret | Description |
|--------|-------------|
| `KEYSTORE_BASE64` | base64-encoded release keystore file |
| `SIGNING_KEY_ALIAS` | Key alias in the keystore |
| `SIGNING_KEY_PASSWORD` | Password for the key |
| `SIGNING_STORE_PASSWORD` | Password for the keystore file |
| `GOOGLE_PLAY_JSON` | Service account JSON for Play Developer API |
| `GRADLE_ENCRYPTION_KEY` | Gradle cache encryption key |

## Server Deploy
| Secret | Description |
|--------|-------------|
| `KUBECONFIG` | Base64-encoded kubeconfig for production cluster |
| `SLACK_WEBHOOK_URL` | Slack incoming webhook for deploy notifications |

## Security Scan
| Secret | Description |
|--------|-------------|
| `NVD_API_KEY` | National Vulnerability Database API key for OWASP check |
| `SEMGREP_APP_TOKEN` | Semgrep Cloud token for SAST |

## Runtime (Kubernetes secrets — apply with kubectl)
| Secret | Description |
|--------|-------------|
| `JWT_SECRET` | 256-bit random string for JWT signing |
| `POSTGRES_PASSWORD` | PostgreSQL database password |
| `GOOGLE_PLAY_KEY` | Google Play API service account key (for purchase verification) |
| `FCM_SERVER_KEY` | Firebase Cloud Messaging server key |
| `GRAFANA_PASSWORD` | Grafana admin password |
