# Task 14 & 15: Configuration Management and Automated Provisioning

## Server Prerequisites

| Requirement   | Details                                    |
|---------------|---------------------------------------------|
| Packages      | Docker, curl, Python 3, apt-transport-https |
| Users         | `habitapp` (application user, docker group) |
| Folders       | `/opt/healthy-habit-tracker`                |
| Files         | Docker image, application JAR               |
| Ports         | 8080 (HTTP)                                 |
| Services      | Docker daemon, application container         |

## Ansible Configuration

### Inventory File (`ansible/inventory.ini`)
Defines the target server(s) and application variables.

### Main Playbook (`ansible/playbook.yml`)
Performs the following:
1. Updates system packages
2. Installs Docker and prerequisites
3. Creates application user and directory
4. Deploys the Docker container with port mapping
5. Configures firewall rules
6. Runs health check validation

### Rollback Playbook (`ansible/rollback.yml`)
Rolls back to the previous Docker image version.

## Running the Playbooks

### First Deployment
```bash
ansible-playbook -i ansible/inventory.ini ansible/playbook.yml
```

### Idempotency Test (Run Again)
```bash
# Running the same playbook again should show "ok" (no changes)
ansible-playbook -i ansible/inventory.ini ansible/playbook.yml
```

### Rollback
```bash
ansible-playbook -i ansible/inventory.ini ansible/rollback.yml \
  -e "rollback_tag=1.0.0"
```

## Idempotency Evidence

When running the playbook a second time, all tasks should report:
- `ok` - No changes needed (already in desired state)
- `changed=0` - Nothing was modified

This demonstrates idempotency: the playbook can be run multiple times safely.

## Health Check

After deployment, the playbook automatically verifies:
```
GET http://localhost:8080/actuator/health
Expected: {"status":"UP"}
```

## Rollback/Recovery Process

1. Stop current container
2. Deploy previous tagged image
3. Verify health check passes
4. Confirm application is functional
