variable "project" {
  description = "Prefiks nazw zasobów"
  type        = string
}

variable "cidr_block" {
  description = "Zakres adresów VPC"
  type        = string
  default     = "10.20.0.0/16"
}

variable "az" {
  description = "Strefa dostępności dla subnetu publicznego"
  type        = string
}
