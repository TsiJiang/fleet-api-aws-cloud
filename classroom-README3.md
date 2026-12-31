# JCC Week 14 Friday: logs, monitoring and troubleshooting on AWS (student project)

This is Wednesday's Fleet API (Spring Boot 3.5.7, Java 21, Maven, H2, AWS SDK S3 client) with
today's TODOs. Comments that say `Step ... done` or `Wed step ... done` are from earlier days; every remaining `TODO` is today's. Today's are marked
`Fri TODO 1` to `Fri TODO 4c`. Three given classes, `FleetSeeder`, `VehicleService` and
`FleetReportService`, already log with SLF4J. The project builds and runs as given.

The lesson **Week 14 Fri: Logs, Monitoring and Troubleshooting on AWS** has the explanations and
the full code. This file is the checklist in the order you use it. Replace `<public-ip>` with your
instance's current Public IPv4 address, angle brackets included.

## 1. Start the instance (AWS console, your account's region, for example United States (Ohio) `us-east-2`)

EC2 > select the stopped `fleet-api` > Instance state > Start instance. Wait for **Running** and all
status checks to pass, then copy the **new** Public IPv4 address. Check that both inbound rules (22
and 8080) allow your current public IP (My IP, or Monday's Custom `/32` fallback). Open
`http://<public-ip>:8080/vehicles/T-301`: Wednesday's service starts by itself. Then connect:

**Windows laptop (PowerShell)**

```powershell
ssh -i "$HOME\.ssh\fleet-key.pem" ec2-user@<public-ip>
```

## 2. Write the code (lesson Parts 2 and 3), in this order

| Step | File | TODO |
|---|---|---|
| 1 | `src/main/java/net/skillspire/fleet/VehicleController.java` | `Fri TODO 3a` imports `org.slf4j.Logger` and `org.slf4j.LoggerFactory`; `3b` the `log` field; `3c` the four `System.out.println` calls become `log.info`; `3d` `log.warn` before the 404 |
| 2 | `src/main/java/net/skillspire/fleet/FleetController.java` | `Fri TODO 4a` imports; `4b` the field with `FleetController.class`; `4c` both `System.out.println` calls become `log.info` |
| 3 | `src/main/resources/application.properties` | `Fri TODO 2a`: `logging.file.name=logs/fleet-api.log` |
| 4 | `pom.xml` | `Fri TODO 1`: the `spring-boot-starter-actuator` dependency (no version). Reload Maven. |
| 5 | `src/main/resources/application.properties` | `Fri TODO 2b`: `management.endpoint.health.show-components=always` |

## 3. Check locally, then build (Windows laptop)

Run `FleetApiApplication` in IntelliJ and wait for `FleetSeeder: saved 4 vehicles to H2`. Then:

**Windows laptop (PowerShell)**

```powershell
curl.exe -i http://localhost:8080/actuator/health
curl.exe -i http://localhost:8080/vehicles/X-999
```

Expect `HTTP/1.1 200` with `"status":"UP"` and `components` with `db`, `diskSpace` and `ping`; then
`HTTP/1.1 404` and a `WARN` line `Vehicle X-999 not found, answering 404` in the console. The file
`logs/fleet-api.log` appears in the project folder with the logger entries (do not commit the `logs`
folder). Stop the app. Maven tool window: `clean`, Ctrl+click `verify`, Run. Expect
`Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

## 4. Redeploy and read the log (lesson Part 4)

**EC2 instance (Linux Bash)**

```bash
sudo systemctl stop fleet-api
```

In the local PowerShell tab, from the project folder (`Test-Path .\target\fleet-api-0.0.1-SNAPSHOT.jar` gives `True`):

**Windows laptop (PowerShell)**

```powershell
scp -i "$HOME\.ssh\fleet-key.pem" .\target\fleet-api-0.0.1-SNAPSHOT.jar ec2-user@<public-ip>:/home/ec2-user/
```

Continue only after `scp` finishes successfully. If it fails, correct the error and rerun `scp` before starting the service.

**EC2 instance (Linux Bash)**

```bash
sudo systemctl start fleet-api
```

Run `sudo journalctl -u fleet-api -f` and wait for a new `FleetSeeder: saved 4 vehicles to H2` line. Press Ctrl+C to stop watching the journal.

From the laptop, `curl.exe -i http://<public-ip>:8080/actuator/health` gives 200 and `"status":"UP"`. Then run `curl.exe -i http://<public-ip>:8080/vehicles/X-999` to produce a 404 and a `WARN` line.

**EC2 instance (Linux Bash)**

```bash
sudo journalctl -u fleet-api -n 20 --no-pager
tail -n 20 ~/logs/fleet-api.log
grep WARN ~/logs/fleet-api.log
```

## 5. CPU metric and alarm (lesson Part 5)

In class, open EC2 > `fleet-api` > Monitoring and find CPU utilization. In lab, use lesson Part 5 to create the `fleet-api-high-cpu` alarm.

## 6. CloudWatch agent and Logs Insights (lesson Part 6)

If ahead in class, follow lesson Part 6 to install the agent, set log retention to 1 week, and run Query 1. Finish those steps in lab and run Queries 2 and 3 there. If the Free Plan blocks a step, follow the instructor's demo. Stay on the Free Plan and attach only the policy named in the lesson.

## 7. Planted failures (lesson Part 7)

For each, break it, run `curl.exe -i --max-time 10 http://<public-ip>:8080/actuator/health` (or the
export for C), gather data, name the root cause, fix it and check again:

| Failure | Break | Symptom | Fix |
|---|---|---|---|
| A | 8080 rule source set to Custom `192.0.2.10/32` | Timeout (`curl: (28)`); `curl -s localhost:8080/actuator/health` on EC2 is `UP` | Restore the original 8080 source (My IP or your current public IP as Custom /32) |
| B | `sudo systemctl stop fleet-api` | Refused quickly (`curl: (7)`); `inactive (dead)` | `sudo systemctl start fleet-api` |
| C | `fleet-reports-write` policy: `/reports/*` changed to `/archive/*` | `POST /fleet/export` gives 500; the log shows `not authorized to perform: s3:PutObject` | Policy back to `/reports/*`, wait, export again |

## 8. Stop the instance

During lab, capture the two query results before the one-week retention expires, the alarm while it has data, other required screenshots and the required 5 to 10 minute recording showing the deployment live. Restart the instance for lab if necessary and repeat section 1's IP and rule checks. EC2 > `fleet-api` > Instance state > Stop instance. Keep the instance, bucket, role, log group and alarm until you have submitted the AWS assignment. Stopping saves compute credits; EBS, S3, stored logs and alarms can still use credits. Part 8 lists the teardown steps for after you submit.

## If something fails

- `/actuator/health` gives 404: reload Maven after `Fri TODO 1`, rebuild, and redeploy.
- `tail: cannot open ...fleet-api.log`: the new JAR is not running yet, or `Fri TODO 2a` is missing.
- No log group: check the role's `CloudWatchAgentServerPolicy`, `-a status`, the `file_path`, and
  make new requests. The agent's own log is
  `/opt/aws/amazon-cloudwatch-agent/logs/amazon-cloudwatch-agent.log`.
- SSH or the browser times out at the start: new public IP, or your home IP changed (Monday's Common mistakes).
