# Fleet Management API — AWS Cloud Deployment

A Spring Boot REST service deployed on AWS EC2 in `us-east-2` and integrated with Amazon S3, CloudWatch, and X-Ray.

### Key Changes From Starter Code

- **Starter Baseline:** Local server on port `8080` with an in-memory H2 database and four seeded vehicles.

- **S3 Report Service:** Added `FleetReportService` with AWS SDK v2 (`2.30.0`) to serialize fleet summary totals into JSON and upload to `reports/fleet-summary.json`.

- **Local & EC2 Config:** Kept `fleet.report.bucket` empty in `application.properties` so IntelliJ runs locally without cloud errors. On EC2, `FLEET_REPORT_BUCKET` is injected via environment variables and authenticated through the instance IAM role (`fleet-ec2-app-role`).

- **Export Endpoint Guardrail:** Updated the export route to `POST /fleet/export` in `FleetController`, returning HTTP `503` if no bucket is configured locally.

- **Observability:** Instrumented for CloudWatch logs, Logs Insights queries, alarms, and X-Ray tracing.

### Endpoints

- `GET /vehicles` — List vehicles (optional `?brand=` filter)

- `GET /vehicles/{id}` — Fetch one vehicle by ID (`200` or `404`)

- `POST /vehicles` — Create a vehicle (`201`)

- `GET /fleet/summary` — Return vehicle count and total daily rate

- `POST /fleet/export` — Upload summary JSON to S3 (`503` if unconfigured)

### Build & Run

```bash
mvn clean verify
java -jar target/fleet-api-0.0.1-SNAPSHOT.jar
```