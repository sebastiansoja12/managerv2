output "vpc_id" {
  description = "ID VPC"
  value       = aws_vpc.this.id
}

output "public_subnet_id" {
  description = "ID subnetu publicznego"
  value       = aws_subnet.this.id
}