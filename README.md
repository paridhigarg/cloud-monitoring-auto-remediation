# Cloud Monitoring & Auto-Remediation (AWS)

Reference implementation for your resume project: detects failures and auto-heals using Prometheus alerts → AWS Lambda → EC2 restart.
Includes Terraform IaC, a Java Lambda handler, Prometheus rule example, and an Ansible playbook stub.

## Diagram (high-level)
Prometheus alert → Alertmanager → SNS (or webhook) → Lambda (Java) → Restart EC2 / container

## Repo layout
```
terraform/
  main.tf
  variables.tf
  outputs.tf
lambda-java/
  pom.xml
  src/main/java/com/paridhi/autoremediation/RestartInstanceHandler.java
prometheus/
  alerts.yml
ansible/
  playbooks/restart_service.yml
.github/workflows/ci.yml
```

## Quick start
- Edit `terraform/variables.tf` values (region, instance_ids)
- `terraform init && terraform plan`
- Build Lambda: `cd lambda-java && mvn -q -DskipTests package` → upload the shaded jar from `target/`
- Hook your Prometheus Alertmanager to publish to the SNS topic created by Terraform

## Safety
This sample restarts instances by ID. In real systems, add guardrails (tags allowlist, cooldowns, SSM checks).

## Next steps (to mirror resume)
- Add S3/CloudWatch logging and metrics
- Extend handler to restart ECS tasks or EKS pods via AWS APIs
- Add Ansible remediation for on-prem hosts
