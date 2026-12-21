#!/usr/bin/env bash
# Builds the service jars + GUI, pushes linux/amd64 images to ECR and redeploys the EC2 host via SSM.
# Usage: scripts/aws/build-and-push.sh [tag]
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
TF="terraform -chdir=$ROOT/infra/terraform"
REGION="${AWS_REGION:-eu-north-1}"
TAG="${1:-$(date +%Y%m%d%H%M%S)}"

APP_REPO="$($TF output -raw ecr_application_url)"
INSTANCE_ID="$($TF output -raw instance_id)"
REGISTRY="${APP_REPO%%/*}"
JAVA_HOME="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home}"
export JAVA_HOME

mvn_in() {
  local dir="$1"
  shift
  (cd "$dir" && mvn -s ~/.m2/manager_settings.xml -q -DskipTests "$@")
}

echo "==> building jars"
mvn_in "$ROOT" -pl Application,ReturningTrackManager/ReturningTrackManagerImpl,Common,EventOutbox,JwtSecurity -am clean install
mvn_in "$ROOT/DeliveryProtection" clean package spring-boot:repackage
mvn_in "$ROOT/RouteTrackerFlow" -pl RouteTrackerFlowImpl -am package
mvn_in "$ROOT/PalletHandlingManager" -pl PalletHandlingManagerCore -am package spring-boot:repackage

aws ecr get-login-password --region "$REGION" | docker login --username AWS --password-stdin "$REGISTRY"

push_service() {
  local name="$1" target="$2" jar="$3"
  echo "==> $name image $TAG"
  docker buildx build --platform linux/amd64 -f "$ROOT/infra/ec2/Dockerfile.app" --build-arg JAR="$jar" \
    -t "$REGISTRY/manager-$name:$TAG" -t "$REGISTRY/manager-$name:latest" --push "$target"
}

push_service application "$ROOT/Application/target" Application-2027.1-SNAPSHOT.jar
push_service returning-manager "$ROOT/ReturningTrackManager/ReturningTrackManagerImpl/target" ReturningTrackManagerImpl-2027.1-SNAPSHOT.jar
push_service route-tracker "$ROOT/RouteTrackerFlow/RouteTrackerFlowImpl/target" RouteTrackerFlowImpl-2027.1-SNAPSHOT.jar
push_service pallet-handling-manager "$ROOT/PalletHandlingManager/PalletHandlingManagerCore/target" PalletHandlingManagerCore-2027.1-SNAPSHOT.jar
push_service delivery-protection "$ROOT/DeliveryProtection/target" DeliveryProtection-2027.1-SNAPSHOT.jar

echo "==> gui image $TAG"
GUI_DIR="$ROOT/../managerv2gui"
GUI_CTX="$(mktemp -d)"
trap 'rm -rf "$GUI_CTX"' EXIT
(cd "$GUI_DIR" && GENERATE_SOURCEMAP=false \
  REACT_APP_SERVER_URL=/v1/api \
  REACT_APP_GATEWAY_URL=/gateway \
  REACT_APP_ENVIRONMENT=production \
  BUILD_PATH="$GUI_CTX/build" npm run build)
cp "$ROOT/infra/ec2/nginx.conf" "$GUI_CTX/default.conf"
docker buildx build --platform linux/amd64 -f "$ROOT/infra/ec2/Dockerfile.gui" \
  -t "$REGISTRY/manager-gui:$TAG" -t "$REGISTRY/manager-gui:latest" --push "$GUI_CTX"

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
