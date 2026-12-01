#!/usr/bin/env bash
# Runs on the EC2 host: refresh .env from Secrets Manager, pull images, restart the stack.
# Usage: deploy.sh [image-tag]   (default: latest)
set -euo pipefail
cd "$(dirname "$0")"
source ./host.env

umask 077
aws secretsmanager get-secret-value --region "$REGION" --secret-id "$SECRET_ID" --query SecretString --output text \
  | jq -r 'to_entries[] | "\(.key)=\(.value)"' > .env
{
  echo "AWS_REGION=$REGION"
  echo "REGISTRY=$REGISTRY"
  echo "APP_IMAGE=$APP_IMAGE"
  echo "GUI_IMAGE=$GUI_IMAGE"
  echo "IMAGE_TAG=${1:-latest}"
} >> .env

TLS_SECRET="$(aws secretsmanager get-secret-value --region "$REGION" --secret-id "${SECRET_ID%/app}/tls" --query SecretString --output text)"
mkdir -p tls
jq -r .certificate <<< "$TLS_SECRET" > tls/cert.pem
jq -r .private_key <<< "$TLS_SECRET" > tls/key.pem

aws ecr get-login-password --region "$REGION" | docker login --username AWS --password-stdin "$REGISTRY"
docker compose pull
docker compose up -d --remove-orphans
docker image prune -f
