#!/usr/bin/env sh
# Generates local development secrets. Nothing produced here may be committed or used outside a developer machine.
#   application-local.properties  - read by the Spring applications (spring.config.import)
#   .env                          - read by docker.compose.yml
# Existing entries are kept, only missing ones are added, so the script is safe to re-run.
set -eu

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
PROPERTIES_FILE="$ROOT_DIR/application-local.properties"
ENV_FILE="$ROOT_DIR/.env"

command -v openssl >/dev/null 2>&1 || { echo "openssl is required" >&2; exit 1; }

touch "$PROPERTIES_FILE" "$ENV_FILE"

has_key() {
    grep -q "^$1=" "$2"
}

value_of() {
    sed -n "s/^$1=//p" "$2" | head -n 1
}

add_missing() {
    if ! has_key "$1" "$3"; then
        printf '%s=%s\n' "$1" "$2" >> "$3"
        echo "added $1 to $(basename "$3")"
    fi
}

if ! has_key POSTGRES_PASSWORD "$ENV_FILE"; then
    echo "NOTE: an existing postgresql_data volume keeps its old password; set POSTGRES_PASSWORD in .env to it" \
         "or recreate the volume (docker compose down -v)."
fi
add_missing POSTGRES_PASSWORD "$(openssl rand -hex 16)" "$ENV_FILE"
add_missing REDIS_PASSWORD "$(openssl rand -hex 16)" "$ENV_FILE"

if ! has_key JWT_PRIVATE_KEY "$PROPERTIES_FILE" || ! has_key JWT_PUBLIC_KEY "$PROPERTIES_FILE"; then
    TMP_DIR="$(mktemp -d)"
    trap 'rm -rf "$TMP_DIR"' EXIT
    openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$TMP_DIR/private.pem" 2>/dev/null
    openssl pkey -in "$TMP_DIR/private.pem" -pubout -out "$TMP_DIR/public.pem"
    sed -i.bak '/^JWT_PRIVATE_KEY=/d;/^JWT_PUBLIC_KEY=/d' "$PROPERTIES_FILE" && rm -f "$PROPERTIES_FILE.bak"
    add_missing JWT_PRIVATE_KEY "$(sed '/-----/d' "$TMP_DIR/private.pem" | tr -d '\n')" "$PROPERTIES_FILE"
    add_missing JWT_PUBLIC_KEY "$(sed '/-----/d' "$TMP_DIR/public.pem" | tr -d '\n')" "$PROPERTIES_FILE"
fi

add_missing CREDENTIALS_ENCRYPTION_KEY "$(openssl rand -hex 32)" "$PROPERTIES_FILE"
add_missing REFRESH_TOKEN_KEY "$(openssl rand -hex 32)" "$PROPERTIES_FILE"
add_missing API_KEY_SECRET "$(openssl rand -hex 32)" "$PROPERTIES_FILE"
add_missing DEVICE_PAIR_KEY "$(openssl rand -hex 32)" "$PROPERTIES_FILE"
add_missing RETURN_TOKEN_CODE_SECRET "$(openssl rand -hex 32)" "$PROPERTIES_FILE"
add_missing HANDOVER_TOKEN_CODE_SECRET "$(openssl rand -hex 32)" "$PROPERTIES_FILE"
add_missing SPRING_DATASOURCE_PASSWORD "$(value_of POSTGRES_PASSWORD "$ENV_FILE")" "$PROPERTIES_FILE"
add_missing REDIS_PASSWORD "$(value_of REDIS_PASSWORD "$ENV_FILE")" "$PROPERTIES_FILE"

# Containers started by docker.compose.yml verify tokens with the same public key and hash return codes with the same secret.
sed -i.bak '/^JWT_PUBLIC_KEY=/d' "$ENV_FILE" && rm -f "$ENV_FILE.bak"
add_missing JWT_PUBLIC_KEY "$(value_of JWT_PUBLIC_KEY "$PROPERTIES_FILE")" "$ENV_FILE"
add_missing RETURN_TOKEN_CODE_SECRET "$(value_of RETURN_TOKEN_CODE_SECRET "$PROPERTIES_FILE")" "$ENV_FILE"
add_missing HANDOVER_TOKEN_CODE_SECRET "$(value_of HANDOVER_TOKEN_CODE_SECRET "$PROPERTIES_FILE")" "$ENV_FILE"

echo "Local secrets ready: $PROPERTIES_FILE, $ENV_FILE"
