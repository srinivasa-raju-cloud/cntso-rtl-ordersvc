# cntso-rtl-ordersvc

> Contoso Retail — Order Management Service  
> Java 17 · Spring Boot 3.2 · In-memory store (no DB) · Azure DevOps · AKS

---

## Enterprise naming convention master reference

Every name in this project follows the same formula: `{org}-{domain}-{service}-{kind}`.  
This makes every artifact — from the GitHub repo to a Kubernetes pod — instantly identifiable in logs, dashboards, cost reports, and pull requests.

### Abbreviations used

| Full name | Abbreviation | Used in |
|---|---|---|
| Contoso | cntso | resource names, short IDs |
| Retail | rtl | resource names, short IDs |
| Order Service | ordersvc | artifact/image/deploy names |
| Development | dev | environment suffix |
| Staging | stg | environment suffix |
| Production | prd | environment suffix |
| East US | eastus | region suffix |

---

## 1. GitHub

| Item | Convention | Example |
|---|---|---|
| Repository | `{org}-{domain}-{service}svc` | `cntso-rtl-ordersvc` |
| Default branch | `main` | `main` |
| Feature branch | `feat/{ticket}-{short-description}` | `feat/CNTSO-RTL-101-create-order-api` |
| Bug branch | `fix/{ticket}-{short-description}` | `fix/CNTSO-RTL-202-tax-calc-rounding` |
| Release branch | `release/{semver}` | `release/1.2.0` |
| Hotfix branch | `hotfix/{ticket}-{description}` | `hotfix/CNTSO-RTL-303-cancel-race` |
| Commit message | `{type}({scope}): {subject}  AB#{id}` | `feat(orders): add cancel endpoint AB#101` |
| PR title | Same as commit | `feat(orders): add cancel endpoint AB#101` |

---

## 2. Maven / Java

| Item | Convention | Example |
|---|---|---|
| groupId | `com.{org}.{domain}` | `com.contoso.retail` |
| artifactId | `{org-abbr}-{domain-abbr}-{service}svc` | `cntso-rtl-ordersvc` |
| version | SemVer `MAJOR.MINOR.PATCH` | `1.0.0` |
| Root package | `com.{org}.{domain}.{service}svc` | `com.contoso.retail.ordersvc` |
| Main class | `{OrgAbbr}{DomainAbbr}{Service}Application` | `CntsoRtlOrderSvcApplication` |
| Interface prefix | `I` | `IRtlOrderService` |
| Domain type prefix | `Rtl` (domain abbreviation) | `RtlOrder`, `RtlOrderStatus` |
| Controller suffix | `Controller` | `RtlOrdersController` |
| Service suffix | `Service` / `ServiceImpl` | `IRtlOrderService`, `RtlOrderServiceImpl` |
| Request DTO suffix | `Request` | `CreateRtlOrderRequest` |
| Response DTO suffix | `Response` | `RtlOrderResponse` |
| Exception suffix | `Exception` | `RtlOrderNotFoundException` |
| Test class suffix | `Test` | `RtlOrderServiceImplTest` |
| Test method pattern | `method_shouldX_whenY` | `createOrder_shouldCalcTotals_whenItemsProvided` |
| Constants | `UPPER_SNAKE_CASE` | `TAX_RATE_PERCENTAGE` |
| Private fields | `camelCase`, no Hungarian | `orderStore`, `taxAmount` |

---

## 3. REST API URL design

```
Base   : /api/v1/rtl/orders
Pattern: /api/{version}/{domain-abbr}/{resource}

GET    /api/v1/rtl/orders                              search with filters
POST   /api/v1/rtl/orders                              create order
GET    /api/v1/rtl/orders/{orderId}                    fetch by UUID
GET    /api/v1/rtl/orders/ref/{orderNumber}            fetch by order number
PATCH  /api/v1/rtl/orders/{orderId}/status             update status
DELETE /api/v1/rtl/orders/{orderId}                    cancel order
GET    /api/v1/rtl/customers/{customerId}/summary      customer summary
```

Order number format: `CNTSO-RTL-{YYYYMMDD}-{5-digit-random}`  
Example: `CNTSO-RTL-20240125-84321`

Error code format: `CNTSO-RTL-{DOMAIN}-{NUMBER}`  
Examples: `CNTSO-RTL-ORD-001` (not found), `CNTSO-RTL-ORD-002` (validation), `CNTSO-RTL-ORD-500` (internal)

---

## 4. Azure resources

| Resource | Convention | Example |
|---|---|---|
| Resource group | `rg-{org}-{domain}-{env}` | `rg-cntso-rtl-dev` |
| AKS cluster | `aks-{org}-{domain}-{env}-{region}` | `aks-cntso-rtl-dev-eastus` |
| Container registry | `{org}{domain}acr` | `cntso-rtl-acr` |
| Key Vault | `kv-{org}-{domain}-{env}` | `kv-cntso-rtl-dev` |
| App Insights | `appi-{org}-{domain}-{env}` | `appi-cntso-rtl-dev` |
| Log Analytics workspace | `law-{org}-{domain}-{env}` | `law-cntso-rtl-dev` |
| Managed Identity | `mi-{org}-{domain}-{service}-{env}` | `mi-cntso-rtl-ordersvc-dev` |
| Storage Account | `st{org}{domain}{env}` (no hyphens, ≤24 chars) | `stcntsortldev` |

---

## 5. Azure DevOps

| Item | Convention | Example |
|---|---|---|
| Organisation | `{org}-{domain}` | `cntso-rtl` |
| Project | `{org}-{domain}-platform` | `cntso-rtl-platform` |
| Pipeline (CI) | `{service}-pipe-ci` | `cntso-rtl-ordersvc-pipe-ci` |
| Pipeline (CD) | `{service}-pipe-cd` | `cntso-rtl-ordersvc-pipe-cd` |
| Pipeline (PR) | `{service}-pipe-pr` | `cntso-rtl-ordersvc-pipe-pr` |
| Pipeline template | `tmpl-{purpose}.yml` | `tmpl-k8s-deploy-steps.yml` |
| Pipeline variable | `VAR_{SCOPE}_{NAME}` | `VAR_ACR_NAME`, `VAR_RG_DEV` |
| Template parameter | `param{PascalName}` | `paramAksClusterName` |
| Variable group | `vargrp-{org}-{domain}-{scope}` | `vargrp-cntso-rtl-shared` |
| Service connection | `svcconn-{type}-{org}-{domain}-{env}` | `svcconn-aks-cntso-rtl-dev` |
| ADO Environment | `env-{org}-{domain}-{env}` | `env-cntso-rtl-dev` |
| Agent pool | `pool-{org}-{domain}` | `pool-cntso-rtl` |
| Artifact (JAR) | `jar-{service}` | `jar-cntso-rtl-ordersvc` |
| Artifact (K8s) | `k8s-{service}` | `k8s-cntso-rtl-ordersvc` |
| Pipeline stage | `stg-{verb}-{resource}` | `stg-build-test`, `stg-deploy-dev` |
| Pipeline job | `job-{verb}-{resource}` | `job-maven-build`, `job-deploy-aks-dev` |
| Work Item prefix | `CNTSO-RTL-{number}` | `CNTSO-RTL-101` |

---

## 6. Docker / ACR

| Item | Convention | Example |
|---|---|---|
| Image name | `{org}-{domain}-{service}svc` | `cntso-rtl-ordersvc` |
| Full image path | `{acr}.azurecr.io/{image}:{tag}` | `cntso-rtl-acr.azurecr.io/cntso-rtl-ordersvc:20240125.3` |
| Image tag | `{yyyyMMdd}.{build-rev}` | `20240125.3` |
| Build arg | `BUILD_VERSION` | `--build-arg BUILD_VERSION=$(VAR_IMAGE_TAG)` |
| Run user | `{org}-{domain}-svc` | `cntso-rtl-svc` |
| Run group | `{org}-{domain}-group` | `cntso-rtl-group` |

---

## 7. Kubernetes

| Resource | Convention | Example |
|---|---|---|
| Namespace | `{org}-{domain}` | `cntso-rtl` |
| Deployment | `{org}-{domain}-{service}-deploy` | `cntso-rtl-ordersvc-deploy` |
| Service | `{org}-{domain}-{service}-svc` | `cntso-rtl-ordersvc-svc` |
| ConfigMap | `{org}-{domain}-{service}-cm` | `cntso-rtl-ordersvc-cm` |
| Secret | `{org}-{domain}-{service}-secret` | `cntso-rtl-ordersvc-secret` |
| HPA | `{org}-{domain}-{service}-hpa` | `cntso-rtl-ordersvc-hpa` |
| ServiceAccount | `{org}-{domain}-{service}-sa` | `cntso-rtl-ordersvc-sa` |
| ACR pull secret | `secret-{org}-{domain}-acr-pull` | `secret-cntso-rtl-acr-pull` |
| File name | `{org}-{domain}-{service}-{kind}.yaml` | `cntso-rtl-ordersvc-deploy.yaml` |
| Overlay folder | `overlays/{env}` | `overlays/dev`, `overlays/stg`, `overlays/prd` |
| Label: name | `app.kubernetes.io/name` | `cntso-rtl-ordersvc` |
| Label: part-of | `app.kubernetes.io/part-of` | `cntso-rtl-platform` |
| Label: team | `team` | `cntso-rtl-platform-engineering` |

---

## 8. ADO team structure

| Team | GitHub handle | Responsibilities |
|---|---|---|
| Platform Leads | `@cntso-rtl/team-platform-leads` | All PRs, architecture decisions |
| DevOps | `@cntso-rtl/team-devops` | Pipelines, Kubernetes, infra |
| Retail Backend | `@cntso-rtl/team-rtl-backend` | Application source code |

---

## 9. Quick-start

### Run locally
```bash
git clone https://github.com/cntso-rtl/cntso-rtl-ordersvc.git
cd cntso-rtl-ordersvc
mvn clean verify
mvn spring-boot:run
# Swagger: http://localhost:8080/swagger-ui.html
# Health:  http://localhost:8080/actuator/health
# Orders:  http://localhost:8080/api/v1/rtl/orders
```

### Azure resources (CLI)
```bash
# Resource groups
az group create --name rg-cntso-rtl-dev --location eastus
az group create --name rg-cntso-rtl-stg --location eastus
az group create --name rg-cntso-rtl-prd --location eastus

# Container Registry
az acr create --name cntso-rtl-acr \
  --resource-group rg-cntso-rtl-dev --sku Standard

# AKS dev cluster
az aks create \
  --resource-group rg-cntso-rtl-dev \
  --name aks-cntso-rtl-dev-eastus \
  --node-count 1 --node-vm-size Standard_B2s \
  --attach-acr cntso-rtl-acr \
  --generate-ssh-keys

# Connect kubectl
az aks get-credentials \
  --resource-group rg-cntso-rtl-dev \
  --name aks-cntso-rtl-dev-eastus
```

### Manual Kubernetes deploy
```bash
kubectl apply -f infra/kubernetes/base/cntso-rtl-ordersvc-ns.yaml
kubectl apply -f infra/kubernetes/overlays/dev/cntso-rtl-ordersvc-cm.yaml

# ACR pull secret
kubectl create secret docker-registry secret-cntso-rtl-acr-pull \
  --docker-server=cntso-rtl-acr.azurecr.io \
  --docker-username=cntso-rtl-acr \
  --docker-password=$(az acr credential show \
      --name cntso-rtl-acr --query "passwords[0].value" -o tsv) \
  --namespace cntso-rtl

kubectl apply -f infra/kubernetes/base/cntso-rtl-ordersvc-deploy.yaml
kubectl apply -f infra/kubernetes/base/cntso-rtl-ordersvc-svc.yaml
kubectl apply -f infra/kubernetes/base/cntso-rtl-ordersvc-hpa.yaml

# Verify
kubectl get pods -n cntso-rtl
kubectl rollout status deployment/cntso-rtl-ordersvc-deploy -n cntso-rtl
kubectl port-forward svc/cntso-rtl-ordersvc-svc 8080:8080 -n cntso-rtl
curl http://localhost:8080/api/v1/rtl/orders
```

### ADO service connections to create
```
svcconn-acr-cntso-rtl-prd      → Docker Registry (ACR)
svcconn-aks-cntso-rtl-dev      → Azure Resource Manager → AKS dev
svcconn-aks-cntso-rtl-stg      → Azure Resource Manager → AKS stg
svcconn-aks-cntso-rtl-prd      → Azure Resource Manager → AKS prd
```

### ADO environments to create
```
env-cntso-rtl-dev   → no approval
env-cntso-rtl-stg   → 1 approver (QA lead)
env-cntso-rtl-prd   → 2 approvers (Tech Lead + Manager)
```
