output "vpc_id" {
  value = module.network.vpc_id
}

output "public_subnet_id" {
  value = module.network.public_subnet_id
}

output "app_url" {
  value = "https://${var.domain}"
}

output "public_ip" {
  value = aws_eip.app.public_ip
}

output "origin_csr" {
  description = "CSR do wklejenia w Cloudflare (SSL/TLS > Origin Server > Create Certificate > Use my private key and CSR)"
  value       = tls_cert_request.origin.cert_request_pem
}

output "instance_id" {
  value = aws_instance.app.id
}

output "ecr_application_url" {
  value = aws_ecr_repository.app["application"].repository_url
}

output "ecr_gui_url" {
  value = aws_ecr_repository.app["gui"].repository_url
}

output "app_secret_name" {
  value = aws_secretsmanager_secret.app.name
}
