# Single EC2 host running docker compose: application + gui + redis + kafka. Postgres lives in RDS.

locals {
  app_dir = "/opt/manager"
}

# ---------- ECR ----------

resource "aws_ecr_repository" "app" {
  for_each = toset(["application", "gui", "returning-manager", "route-tracker", "pallet-handling-manager"])

  name                 = "${var.project}-${each.key}"
  image_tag_mutability = "MUTABLE"
  force_delete         = true
}

resource "aws_ecr_lifecycle_policy" "app" {
  for_each   = aws_ecr_repository.app
  repository = each.value.name

  policy = jsonencode({
    rules = [{
      rulePriority = 1
      description  = "keep last 10 images"
      selection    = { tagStatus = "any", countType = "imageCountMoreThan", countNumber = 10 }
      action       = { type = "expire" }
    }]
  })
}

# ---------- Database (Aurora without VPC, reached through its internet access gateway with IAM auth only) ----------

data "aws_rds_cluster" "db" {
  cluster_identifier = var.db_cluster_identifier
}

# ---------- Secrets ----------

resource "tls_private_key" "jwt" {
  algorithm = "RSA"
  rsa_bits  = 2048
}

resource "random_password" "redis" {
  length  = 32
  special = false
}

resource "random_id" "key" {
  for_each    = toset(["CREDENTIALS_ENCRYPTION_KEY", "REFRESH_TOKEN_KEY", "API_KEY_SECRET", "DEVICE_PAIR_KEY"])
  byte_length = 32
}

resource "aws_secretsmanager_secret" "app" {
  name                    = "${var.project}/app"
  recovery_window_in_days = 0
}

resource "aws_secretsmanager_secret_version" "app" {
  secret_id = aws_secretsmanager_secret.app.id
  secret_string = jsonencode(merge(
    { for k, v in random_id.key : k => v.hex },
    {
      SPRING_DATASOURCE_URL      = "jdbc:aws-wrapper:postgresql://${data.aws_rds_cluster.db.endpoint}:5432/${var.db_name}?wrapperPlugins=iam&sslmode=require"
      SPRING_DATASOURCE_USERNAME = var.db_username
      SPRING_DATASOURCE_PASSWORD = ""
      DB_ENDPOINT                = data.aws_rds_cluster.db.endpoint
      REDIS_PASSWORD             = random_password.redis.result
      # Same format as scripts/generate-dev-secrets.sh: base64 body without PEM header and newlines
      JWT_PRIVATE_KEY = replace(replace(tls_private_key.jwt.private_key_pem_pkcs8, "/-----[A-Z ]+-----/", ""), "\n", "")
      JWT_PUBLIC_KEY  = replace(replace(tls_private_key.jwt.public_key_pem, "/-----[A-Z ]+-----/", ""), "\n", "")
    }
  ))
}

# ---------- IAM ----------

resource "aws_iam_role" "app" {
  name = "${var.project}-app-ec2"
  assume_role_policy = jsonencode({
    Version   = "2012-10-17"
    Statement = [{ Effect = "Allow", Principal = { Service = "ec2.amazonaws.com" }, Action = "sts:AssumeRole" }]
  })
}

resource "aws_iam_role_policy_attachment" "app" {
  for_each = toset([
    "arn:aws:iam::aws:policy/AmazonSSMManagedInstanceCore",
    "arn:aws:iam::aws:policy/AmazonEC2ContainerRegistryReadOnly",
  ])
  role       = aws_iam_role.app.name
  policy_arn = each.value
}

resource "aws_iam_role_policy" "app_secret" {
  name = "read-app-secret"
  role = aws_iam_role.app.id
  policy = jsonencode({
    Version   = "2012-10-17"
    Statement = [{ Effect = "Allow", Action = "secretsmanager:GetSecretValue", Resource = aws_secretsmanager_secret.app.arn }]
  })
}

resource "aws_iam_role_policy" "app_db" {
  name = "rds-iam-connect"
  role = aws_iam_role.app.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect   = "Allow"
      Action   = "rds-db:connect"
      Resource = "arn:aws:rds-db:${var.region}:${data.aws_caller_identity.current.account_id}:dbuser:${data.aws_rds_cluster.db.cluster_resource_id}/${var.db_username}"
    }]
  })
}

data "aws_caller_identity" "current" {}

resource "aws_iam_instance_profile" "app" {
  name = "${var.project}-app-ec2"
  role = aws_iam_role.app.name
}

# ---------- Network ----------

resource "aws_security_group" "app" {
  name        = "${var.project}-app"
  description = "Manager app host (HTTP in, all out; shell via SSM, no SSH)"
  vpc_id      = module.network.vpc_id

  ingress {
    description = "HTTP"
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = var.http_allowed_cidrs
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

# ---------- EC2 ----------

data "aws_ssm_parameter" "al2023" {
  name = "/aws/service/ami-amazon-linux-latest/al2023-ami-kernel-default-x86_64"
}

resource "aws_instance" "app" {
  ami                    = data.aws_ssm_parameter.al2023.value
  instance_type          = var.instance_type
  subnet_id              = module.network.public_subnet_id
  vpc_security_group_ids = [aws_security_group.app.id]
  iam_instance_profile   = aws_iam_instance_profile.app.name

  metadata_options {
    http_tokens = "required"
    # containers need one extra hop to reach IMDS for the instance role credentials
    http_put_response_hop_limit = 2
  }

  root_block_device {
    volume_size = 30
    volume_type = "gp3"
    encrypted   = true
  }

  user_data = templatefile("${path.module}/../ec2/user-data.sh.tftpl", {
    app_dir       = local.app_dir
    region        = var.region
    secret_id     = aws_secretsmanager_secret.app.name
    registry      = split("/", aws_ecr_repository.app["application"].repository_url)[0]
    app_image     = aws_ecr_repository.app["application"].repository_url
    gui_image     = aws_ecr_repository.app["gui"].repository_url
    compose_file  = file("${path.module}/../ec2/docker-compose.yml")
    deploy_script = file("${path.module}/../ec2/deploy.sh")
  })

  tags = { Name = "${var.project}-app" }

  lifecycle {
    # user-data only bootstraps the host; build-and-push.sh uploads docker-compose.yml and deploy.sh on every deploy
    ignore_changes = [ami, user_data]
  }
}

resource "aws_eip" "app" {
  instance = aws_instance.app.id
  domain   = "vpc"
  tags     = { Name = "${var.project}-app" }
}
