# Fleet Management API — AWS Cloud Deployment & Observability (`fleet-api-aws-cloud`)

A cloud-native extension of the Spring Boot Fleet Management API, deployed on AWS EC2 (`us-east-2`) and instrumented for production storage, logging, monitoring, distributed tracing, and performance optimization.

---

## Project Evolution: Initial Starter vs. Cloud-Native Implementation

### What the Initial Application Did (Week 14 Starter)
* **Local REST API:** Provided basic CRUD and summary endpoints (`/vehicles`, `/vehicles/{id}`, `/fleet/summary`) running locally on port `8080`.
* **In-Memory Persistence:** Seeded four sample vehicles (`Car`, `Truck`, `ElectricCar`, `ElectricScooter`) into an ephemeral H2 database on startup.
* **Basic Console Output:** Relied on standard `System.out.println` statements for local debugging with no persistent storage, log aggregation, or telemetry.

### What Was Added for AWS Cloud Operations
* **Cloud Infrastructure & IAM Security:** Provisioned an AWS EC2 instance in `us-east-2` (Ohio) secured via tightly scoped Security Group rules and an attached IAM Role (`fleet-ec2-app-role`), eliminating hardcoded AWS credentials.
* **Amazon S3 Integration:** Added AWS SDK v2 (`s3`) and a `POST /fleet/summary/export` endpoint that serializes live fleet summary metrics into JSON and writes timestamped report objects directly to S3 (`jcc-fleet-reports-xavier-2026`).
* **Centralized Logging & Monitoring (CloudWatch):** Replaced console prints with structured logging collected by the CloudWatch Agent, paired with CloudWatch Logs Insights queries and threshold alarms.
* **Distributed Tracing (AWS X-Ray):** Instrumented request flows across controller, service, and external AWS SDK calls to visualize service maps and trace latency.
* **Performance Optimization & RCA:** Profiled and resolved an intentional application bottleneck with measurable before-and-after latency metrics, alongside a CloudWatch-driven root cause analysis walkthrough.

---

## Tech Stack & AWS Services
* **Backend:** Java 21, Spring Boot 3.5.7, Spring Web, Spring Data JPA, H2 Database, Jackson
* **Cloud Compute & Storage:** AWS EC2 (`us-east-2`), Amazon S3, AWS IAM
* **Observability & Operations:** Amazon CloudWatch (Logs, Logs Insights, Alarms), AWS X-Ray

---

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/vehicles` | Retrieve all vehicles (supports optional `?brand=` query filter) |
| `GET` | `/vehicles/{id}` | Retrieve a single vehicle summary by ID (`200` or `404`) |
| `POST` | `/vehicles` | Add a new vehicle to the fleet (`201 Created`) |
| `GET` | `/fleet/summary` | Calculate total vehicle count and combined daily rental rate |
| `POST` | `/fleet/summary/export` | Export the current `FleetSummary` JSON report to Amazon S3 |

---

## Configuration (`application.properties`)
Authentication to AWS services is handled automatically via the EC2 instance's attached IAM role (`DefaultCredentialsProvider`). No access keys or secrets are stored in this repository.

```properties
spring.application.name=fleet-api
spring.datasource.url=jdbc:h2:mem:fleet;DB_CLOSE_DELAY=-1;NON_KEYWORDS=YEAR
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

aws.s3.bucket-name=jcc-fleet-reports-xavier-2026
aws.region=us-east-2
```

---

## Running Locally & Building
```bash
# Run tests and package the executable JAR
mvn clean verify

# Start the application locally
java -jar target/fleet-api-0.0.1-SNAPSHOT.jar
```