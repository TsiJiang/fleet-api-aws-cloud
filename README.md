# JCC Week 14 Monday: run the Fleet API on EC2 (student project)

This is the finished Week 13 Fleet API (Spring Boot 3.5.7, Java 21, Maven, H2). Use it if your
own Week 13 project or JAR does not work. If yours works, keep using it: the code is the same.
There is no Java code to write today. The `TODO ... done` comments are from Week 13.

The lesson **Week 14 Mon: Cloud Basics and the Fleet API on EC2** has the explanations. This file
is the checklist in the order you use it. Replace `<public-ip>` with your instance's Public IPv4
address, including the angle brackets.

## 1. Build the JAR (Windows laptop)

1. IntelliJ: File > Open, choose this folder (the one with `pom.xml`). Project SDK JDK 21
   (File > Project Structure); Maven Runner JRE set to Project JDK.
2. Maven tool window > Lifecycle: click `clean`, Ctrl+click `verify`, Run. Expect
   `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.
3. `target/fleet-api-0.0.1-SNAPSHOT.jar` now exists (about 50 MB).

## 2. Check the SSH client (Windows laptop, PowerShell)

```powershell
ssh -V
```

Expect a line such as `OpenSSH_for_Windows_9.5p1`. If `ssh` is not recognized, tell the instructor.

## 3. Launch the instance (AWS console, region US West (Oregon))

EC2 > Launch instance. Name it `fleet-api`. Choose the 64-bit (x86) Amazon Linux 2023 AMI, a Free tier eligible `t3.micro` or another Free tier eligible x86-compatible type, and a new RSA `.pem` key pair named `fleet-key`. Keep the default VPC and subnet settings and enable **Auto-assign public IP**. Create a security group with SSH and Custom TCP port `8080`, both from My IP. Keep the default 8 GiB disk. Wait for Running and passing status checks, then copy the Public IPv4 address.

## 4. Connect and install Java 21

The `Move-Item` command assumes the key is in your default Downloads folder. If it was downloaded elsewhere or under a different name, replace the first quoted path with the actual file path. If the destination already exists, ask the instructor before overwriting it.

**Windows laptop (PowerShell)**

```powershell
New-Item -ItemType Directory -Force "$HOME\.ssh"
Move-Item "$HOME\Downloads\fleet-key.pem" "$HOME\.ssh\fleet-key.pem"
ssh -i "$HOME\.ssh\fleet-key.pem" ec2-user@<public-ip>
```

Answer `yes` to the first-connection question. The prompt becomes `[ec2-user@ip-... ~]$`.

**EC2 instance (Linux Bash)**

```bash
sudo dnf install -y java-21-amazon-corretto-headless
java -version
```

Expect a first line starting `openjdk version "21.` and a line naming Corretto.

## 5. Copy the JAR and run it

**Windows laptop (PowerShell)**, in a second IntelliJ Terminal tab. Run `Test-Path .\target\fleet-api-0.0.1-SNAPSHOT.jar`. If it returns `False`, navigate to the project folder containing the built JAR before running `scp`.

```powershell
scp -i "$HOME\.ssh\fleet-key.pem" .\target\fleet-api-0.0.1-SNAPSHOT.jar ec2-user@<public-ip>:/home/ec2-user/
```

**EC2 instance (Linux Bash)**, in the SSH window:

```bash
ls -lh
java -jar fleet-api-0.0.1-SNAPSHOT.jar
```

Wait for `Started FleetApiApplication in ... seconds` and `FleetSeeder: saved 4 vehicles to H2`.

## 6. Check it from your laptop

| Request (browser, type `http://`) | Expected |
|---|---|
| `http://<public-ip>:8080/vehicles/T-301` | `{"id":"T-301","brand":"Volvo","year":2020,"dailyRate":200}` |
| `http://<public-ip>:8080/vehicles` | the four vehicles |
| `http://<public-ip>:8080/fleet/summary` | `{"vehicleCount":4,"totalDailyRate":360}` |

**Windows laptop (PowerShell)**: the 404 check prints the status line.

```powershell
curl.exe -i http://<public-ip>:8080/vehicles/X-999
```

Expect `HTTP/1.1 404` as the first line.

## 7. Stop everything

1. SSH window: Ctrl+C stops the app; `exit` returns to PowerShell.
2. EC2 console: select `fleet-api`, Instance state > Stop instance. Do not terminate it; Wednesday
   uses it. It gets a new public IP when you start it again.

## If something fails

- If SSH or the browser times out, check the current public IPv4 address and the security group rule for that port. Update My IP if your address changed. If **My IP** is not offered when you edit the rule, choose **Custom** and enter your current public IPv4 address followed by `/32`. You can find that address at https://checkip.amazonaws.com. Do not enter the EC2 instance's public IP as the source.
- `Permission denied (publickey)`: use `-i` with `fleet-key.pem` and the user `ec2-user`.
- `WARNING: UNPROTECTED PRIVATE KEY FILE!` Reset the key file's permissions and grant read access to your Windows account, then retry SSH.

**Windows laptop (PowerShell)**

```powershell
icacls.exe "$HOME\.ssh\fleet-key.pem" /reset
icacls.exe "$HOME\.ssh\fleet-key.pem" /grant:r "$($env:USERNAME):(R)"
icacls.exe "$HOME\.ssh\fleet-key.pem" /inheritance:r
```

- If you copied `<public-ip>` literally, replace it, brackets included, with the instance's Public IPv4 address.
