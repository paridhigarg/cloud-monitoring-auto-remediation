variable "region" {
  type        = string
  description = "AWS region"
  default     = "us-east-1"
}

variable "lambda_jar_path" {
  type        = string
  description = "Path to the packaged Lambda jar"
}

variable "allow_tag" {
  type        = string
  description = "Only act on instances with this tag key (safety guard)"
  default     = "AutoRemediate"
}
