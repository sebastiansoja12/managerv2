variable "region" {
  description = "Region AWS"
  type        = string
  default     = "eu-north-1"
}

variable "project" {
  description = "Prefiks nazw i tag Project"
  type        = string
  default     = "manager"
}

variable "instance_type" {
  description = "Typ instancji EC2 (x86_64 - obrazy budowane jako linux/amd64; konto na free planie dopuszcza tylko typy free-tier)"
  type        = string
  default     = "m7i-flex.large"
}

variable "http_allowed_cidrs" {
  description = "Adresy, z których GUI jest dostępne na porcie 80"
  type        = list(string)
  default     = ["0.0.0.0/0"]
}

variable "db_cluster_identifier" {
  description = "Identyfikator klastra Aurora"
  type        = string
  default     = "database-1"
}

variable "db_name" {
  description = "Baza aplikacji w RDS"
  type        = string
  default     = "manager"
}

variable "db_username" {
  description = "Użytkownik aplikacji w RDS z rolą rds_iam (tworzony ręcznie przez psql)"
  type        = string
  default     = "manager_app"
}
