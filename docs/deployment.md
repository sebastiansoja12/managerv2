# Deployment

## Production Environment

The production environment runs at **https://app.managerv2.net**.

- AWS `eu-north-1`: one EC2 host runs `Application`, `ReturningTrackManager`, `RouteTrackerFlow`,
  `PalletHandlingManager`, the GUI (nginx), Redis, Kafka and MongoDB with Docker Compose.
- PostgreSQL is Aurora Serverless v2 (databases `manager`, `rm`, `rt`). Services log in with IAM tokens through the
  AWS Advanced JDBC Wrapper, without passwords.
- Cloudflare proxies the domain and serves the public certificate. The host accepts traffic only from Cloudflare and
  nginx uses a Cloudflare Origin certificate.
- Infrastructure is Terraform in `infra/terraform`, the runtime stack is in `infra/ec2`. Deployment runs through
  `scripts/aws/build-and-push.sh`, which builds the jars and the GUI, pushes the images to ECR and restarts the host
  through SSM.
- Not deployed: Eureka, Gateway (nginx routes `/gateway/<service>/` instead) and DeliveryProtection.

## Local Docker Stack

Compose stack, started from the repository root:

```bash
docker compose -f docker.compose.yml up -d
```

Stopping all services while keeping their containers and database volumes:

```bash
docker compose -f docker.compose.yml stop
```

`docker compose -f docker.compose.yml start` starts the existing containers again.
`docker compose -f docker.compose.yml down` removes the stack's containers and network; named database
volumes are kept unless `--volumes` is given.

The stack is defined in `docker.compose.yml` under the project name `managerv2`. It contains PostgreSQL,
MongoDB, Redis, ZooKeeper, Kafka, Kafka UI, Debezium Connect, MailHog (http://localhost:8025), Jaeger,
Elasticsearch, Kibana, the `event-journal` (Logstash indexing every Kafka topic with its headers into
Elasticsearch `manager-events-*`, browsable in Kibana), Ollama, Eureka, Gateway, Returning Manager and
Route Tracker. The main `Application` runs outside the stack (see [Build and Run](configuration.md#build-and-run)).

The root `Dockerfile` and `Application/Dockerfile` both build the main
`Application` jar and expose port `8080`.

```bash
docker build -t manager-v2-backend .
```

Separate Dockerfiles are available for:

- `Gateway` on port `8088`
- `EurekaServer` on port `8761`

