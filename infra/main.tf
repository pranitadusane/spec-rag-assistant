terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
}

variable "aws_region" {
  default = "us-west-2"
}

resource "aws_s3_bucket" "engineering_specs" {
  bucket_prefix = "spec-rag-engineering-docs-"
}

resource "aws_s3_bucket_versioning" "specs_versioning" {
  bucket = aws_s3_bucket.engineering_specs.id
  versioning_configuration {
    status = "Enabled"
  }
}
