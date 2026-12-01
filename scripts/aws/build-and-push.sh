#!/usr/bin/env bash
# Builds the application jar + GUI, pushes linux/amd64 images to ECR and redeploys the EC2 host via SSM.
# Usage: scripts/aws/build-and-push.sh [tag]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
TF="terraform -chdir=$ROOT/infra/terraform"
REGION="${AWS_REGION:-eu-north-1}"
TAG="${1:-$(date +%Y%m%d%H%M%S)}"

APP_REPO="$($TF output -raw ecr_application_url)"
GUI_REPO="$($TF output -raw ecr_gui_url)"
INSTANCE_ID="$($TF output -raw instance_id)"
REGISTRY="${APP_REPO%%/*}"

echo "==> building jar"
(cd "$ROOT" && JAVA_HOME="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home}" \
  mvn -s ~/.m2/manager_settings.xml -q -pl Application -am package -DskipTests)

aws ecr get-login-password --region "$REGION" | docker login --username AWS --password-stdin "$REGISTRY"

echo "==> application image $TAG"
docker buildx build --platform linux/amd64 -f "$ROOT/infra/ec2/Dockerfile.app" \
  -t "$APP_REPO:$TAG" -t "$APP_REPO:latest" --push "$ROOT/Application/target"

echo "==> gui image $TAG"
GUI_DIR="$ROOT/../managerv2gui"
GUI_CTX="$(mktemp -d)"
trap 'rm -rf "$GUI_CTX"' EXIT
(cd "$GUI_DIR" && GENERATE_SOURCEMAP=false \
  REACT_APP_SERVER_URL=/v1/api \
  REACT_APP_GATEWAY_URL=/v1/api \
  REACT_APP_ENVIRONMENT=production \
  BUILD_PATH="$GUI_CTX/build" npm run build)
cp "$GUI_DIR/docker/nginx/default.conf" "$GUI_CTX/default.conf"
docker buildx build --platform linux/amd64 -f "$ROOT/infra/ec2/Dockerfile.gui" \
  -t "$GUI_REPO:$TAG" -t "$GUI_REPO:latest" --push "$GUI_CTX"

echo "==> deploying $TAG to $INSTANCE_ID"
COMPOSE_B64="$(base64 < "$ROOT/infra/ec2/docker-compose.yml" | tr -d '\n')"
DEPLOY_B64="$(base64 < "$ROOT/infra/ec2/deploy.sh" | tr -d '\n')"
CMD_ID="$(aws ssm send-command --region "$REGION" --instance-ids "$INSTANCE_ID" \
  --document-name AWS-RunShellScript \
  --parameters "commands=[\"echo $COMPOSE_B64 | base64 -d > /opt/manager/docker-compose.yml\",\"echo $DEPLOY_B64 | base64 -d > /opt/manager/deploy.sh\",\"chmod +x /opt/manager/deploy.sh\",\"/opt/manager/deploy.sh $TAG\"]" \
  --query Command.CommandId --output text)"
aws ssm wait command-executed --region "$REGION" --command-id "$CMD_ID" --instance-id "$INSTANCE_ID" || true
aws ssm get-command-invocation --region "$REGION" --command-id "$CMD_ID" --instance-id "$INSTANCE_ID" \
  --query '{status:Status,out:StandardOutputContent,err:StandardErrorContent}' --output text

echo "==> $($TF output -raw app_url)"
