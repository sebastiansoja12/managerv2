terraform {
  backend "s3" {
    key          = "manager/terraform.tfstate"
    region       = "eu-north-1"
    encrypt      = true
    use_lockfile = true
  }
}