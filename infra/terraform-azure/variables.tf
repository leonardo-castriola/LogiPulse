variable "project_name" {
  description = "Nome base dos recursos do LogiPulse na Azure"
  type        = string
  default     = "logipulse"
}

variable "environment" {
  description = "Ambiente de implantação (dev, staging, prod)"
  type        = string
  default     = "dev"
}

variable "location" {
  description = "Região Azure"
  type        = string
  default     = "brazilsouth"
}

variable "postgres_admin_username" {
  description = "Usuário administrador do PostgreSQL Flexible Server"
  type        = string
  default     = "logipulseadmin"
}

variable "postgres_admin_password" {
  description = "Senha do administrador do PostgreSQL Flexible Server"
  type        = string
  sensitive   = true
}
