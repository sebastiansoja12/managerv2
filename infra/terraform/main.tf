module "network" {
  source = "./modules/network"

  project = var.project
  az      = "${var.region}a"
}
