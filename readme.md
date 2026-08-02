# API & Testing Guide

Quick guide for running and testing the Investment Workflow API.

## Prerequisites

- **Java Development Kit (JDK)**: `17` or higher
- **Build Tool**: Maven `3.8+` (or use the provided Maven Wrapper `./mvnw`)
- **Container Runtime**: Docker & Docker Compose (for running Apache Kafka & Zookeeper)

## Quick Start

### 1. Start Infrastructure (Kafka & Zookeeper)
```bash
docker-compose up -d
```

### 2. Build & Run Application
```bash
# Build project
./mvnw clean package

# Run application (default port 8005)
./mvnw spring-boot:run
```

## Application Configuration

- **App Port**: `8005`
- **BPMN File**: `src/main/resources/bpmn/workFlow.bpmn2`
- **Kafka Topics**:
  - `investor-notifications`
  - `escalation-notifications`

## Endpoints

### 1. Start Investment Workflow
- **POST** `/api/investment`

Request payload:
```json
{
  "investorName": "John Doe",
  "investorEmail": "john@example.com",
  "companyName": "Acme Corp",
  "investmentAmount": 150000.00,
  "nationalId": "12345678901234",
  "taxId": "98765432109876",
  "slaDuration": "PT24H"
}
```

### 2. Get User Tasks
- **GET** `/api/user/tasks/{userIdOrGroupId}`

- **Group IDs** (query department tasks): `HR`, `Sales`, `Manager`, `Admin`, `Back office`, `Admin_Managers`.
- **User IDs** (query specific person tasks): Any user name like `ali`, `ahmed`, `kaled`, `maryam`.

### 3. Claim Task
- **POST** `/api/user/tasks/{taskId}/claim?userId={userId}`

- **Valid User IDs**: Any user name (`ali`, `ahmed`, `kaled`, `maryam`).
- **Rule**: Do **NOT** use exact Group names (`HR`, `Sales`, `Manager`, `Admin`, `Back office`) as `userId`, because jBPM stores Group IDs and User IDs in separate entities.

### 4. Start Task
- **POST** `/api/user/tasks/{taskId}/start?userId={userId}`

### 5. Complete Task
- **POST** `/api/user/tasks/complete?taskId={taskId}&userId={userId}`

Pass output variables in JSON body (e.g., `{"taskApproved": true}`).

---

## Test Flows

### Flow 1: Missing Data (Data Collection)

If `nationalId` or `taxId` is empty when starting the process, jBPM flags missing data and assigns `Collect Missing Data` task to group `HR`.

1. Start process with empty fields:
```bash
curl -X POST http://localhost:8005/api/investment \
  -H "Content-Type: application/json" \
  -d '{"investorName":"John","investorEmail":"john@example.com","companyName":"Acme","investmentAmount":10000,"nationalId":"","taxId":""}'
```

2. Fetch pending task for HR:
```bash
curl http://localhost:8005/api/user/tasks/HR
```

3. Claim, start, and submit missing values:
```bash
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID>/claim?userId=HR"
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID>/start?userId=HR"
curl -X POST "http://localhost:8005/api/user/tasks/complete?taskId=<TASK_ID>&userId=HR" \
  -H "Content-Type: application/json" \
  -d '{"investorName":"John","investorEmail":"john@example.com","companyName":"Acme","investmentAmount":10000,"nationalId":"12345678901234","taxId":"98765432109876"}'
```

### Flow 2: 3 Approvals Flow

When risk evaluation requires department approvals:

1. HR Approval:
```bash
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID1>/claim?userId=HR"
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID1>/start?userId=HR"
curl -X POST "http://localhost:8005/api/user/tasks/complete?taskId=<TASK_ID1>&userId=HR" -H "Content-Type: application/json" -d '{"taskApproved": true}'
```

2. Sales Approval:
```bash
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID2>/claim?userId=Sales"
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID2>/start?userId=Sales"
curl -X POST "http://localhost:8005/api/user/tasks/complete?taskId=<TASK_ID2>&userId=Sales" -H "Content-Type: application/json" -d '{"taskApproved": true}'
```

3. Manager Approval:
```bash
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID3>/claim?userId=Manager"
curl -X POST "http://localhost:8005/api/user/tasks/<TASK_ID3>/start?userId=Manager"
curl -X POST "http://localhost:8005/api/user/tasks/complete?taskId=<TASK_ID3>&userId=Manager" -H "Content-Type: application/json" -d '{"taskApproved": true}'
```

Once 3 approvals are recorded, the workflow completes company registration and sends notification to Kafka `investor-notifications`.

### Flow 3: SLA Escalation & Rejection

- If approval task exceeds `slaDuration`, an `SLA Escalation Action` task is assigned to `Admin_Managers`.
- Completing the escalation task triggers Kafka notification to `escalation-notifications`.

## Checking Kafka Messages

```bash
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic investor-notifications --from-beginning
kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic escalation-notifications --from-beginning
```
