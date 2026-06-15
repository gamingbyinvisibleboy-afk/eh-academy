# Vault Agent — auto-renews tokens and writes secrets as env files.
# Runs as init container in each service pod.
# See: https://developer.hashicorp.com/vault/docs/agent-and-proxy/agent

vault {
  address = "https://vault.ehacademy.internal:8200"
}

auto_auth {
  method {
    type = "kubernetes"
    config = {
      role = "ehacademy-app"
    }
  }
  sink {
    type = "file"
    config = {
      path = "/vault/token"
    }
  }
}

template {
  source      = "/vault/templates/app-secrets.tpl"
  destination = "/vault/secrets/app-secrets.env"
  perms       = 0400
}
