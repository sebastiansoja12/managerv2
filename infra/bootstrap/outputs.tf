output "state_bucket_name" {
  description = "Bucket S3"
  value       = aws_s3_bucket.state.bucket
}

output "vpc_id" {
  value = module.network.vpc_id
}

output "public_subnet_id" {
  value = module.network.public_subnet_id
}