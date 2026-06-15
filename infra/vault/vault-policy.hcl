# Vault policy — ehacademy app services
# Apply: vault policy write ehacademy-app vault/vault-policy.hcl

path "secret/data/ehacademy/*" {
  capabilities = ["read"]
}

path "secret/data/ehacademy/jwt" {
  capabilities = ["read"]
}

path "secret/data/ehacademy/postgres" {
  capabilities = ["read"]
}

path "secret/data/ehacademy/google-play" {
  capabilities = ["read"]
}

path "secret/data/ehacademy/fcm" {
  capabilities = ["read"]
}

# Deny writes from application pods
path "secret/data/ehacademy/*" {
  capabilities = ["deny"]
  denied_parameters = { "*" = [] }
}
