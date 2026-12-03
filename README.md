# Doctor's Office Appointment Scheduling App

CST-323 Cloud Computing, CLC Project, **Group A2**: Imam Bearat and Eliezer Centeno Paz

This is a Spring Boot web app for a doctor's office. Patients register, see open times, book a visit, and can reschedule or cancel it. Office staff manage visit types, open time slots, and see every appointment.

**Milestone 5 (final, v1.0.0):** the finished app on **Microsoft Azure** with DevOps (entry/exit logging, Loggly, Uptime Robot, GitHub Actions), JavaDoc on every class, method, and field, and a refactoring pass.

**Live app:** https://appt-scheduler-a2.kindpond-56c86e8c.westus2.azurecontainerapps.io

## Tech stack
| Layer | Technology |
|---|---|
| Language | Java 21 (LTS) |
| Web framework | Spring Boot 3.5 (Spring MVC, DI) |
| Views | Thymeleaf 3.1 + Bootstrap 5.3 (responsive) |
| Security | Spring Security 6 (form login, BCrypt, roles) |
| Persistence | Spring Data JPA / Hibernate 6 (DAO pattern) |
| Database | MySQL 8 |
| Build | Maven 3.9 |
| Logging | SLF4J + Logback; `MethodLoggingAspect` (entry/exit of every controller, service, and repository method) and `LoggingInterceptor` (requests) |
| Cloud logging | Loggly (`logback-ext-loggly`, `cloud` profile) |
| Monitoring | Spring Boot Actuator `/actuator/health` + Uptime Robot |
| Build pipeline | GitHub Actions (`.github/workflows/build.yml`) |
| Tests | JUnit 5 + Mockito (10 unit tests) |
| Code documentation | JavaDoc (`maven-javadoc-plugin`) |
| Container | Docker (multi-stage build, Java 21 JRE image) |
| Cloud | Azure Container Apps + Azure Database for MySQL Flexible Server 8.4 |

## Architecture (N-Layer)
```
controller/  -> presentation: Spring MVC controllers + Thymeleaf views (templates/)
service/     -> business rules: AppointmentService, TimeSlotService, VisitTypeService, UserService
repository/  -> data access (DAO): Spring Data JPA interfaces
model/       -> JPA entities: User, VisitType, TimeSlot, Appointment
config/      -> SecurityConfig, WebConfig + LoggingInterceptor, MethodLoggingAspect, ClockConfig, DataInitializer
dto/         -> form objects with Bean Validation (shared rules in FormPatterns)
exception/   -> business exceptions, handled by controller/GlobalExceptionHandler
database/    -> appointment_scheduler.sql (DDL + seed data)
```

## Run it locally
**Prerequisites:** JDK 21, MySQL 8, and an IDE (Spring Tool Suite or IntelliJ). Maven 3.9 is only needed if you run from a terminal.

1. **Clone**
   ```
   git clone https://github.com/ibearat82/appointment-scheduler.git
   cd appointment-scheduler
   ```
2. **Create the database.** In MySQL Workbench, open `database/appointment_scheduler.sql` and run the whole script. From a terminal, you can run `mysql -u root -p < database/appointment_scheduler.sql` instead.
   The script creates the `appointment_scheduler` database, its 4 tables, 4 visit types, 3 weeks of weekday time slots, and two test accounts.
3. **Set the database login.** The defaults in `src/main/resources/application.properties` are user `root` and password `root`. If your MySQL password is different, set environment variables rather than editing the file:
   - `DB_USERNAME`, `DB_PASSWORD`, and optionally `DB_URL`

   In STS, set them under Run → Run Configurations → Environment. In IntelliJ, use Run → Edit Configurations → Environment variables.
4. **Run.** Start `AppointmentSchedulerApplication` from the IDE, or run `mvn spring-boot:run`.
5. Open **http://localhost:8080**

### Test accounts (test data only)
| Role | Email | Password |
|---|---|---|
| Office staff (admin) | admin@clinic.test | Admin123! |
| Patient | patient@clinic.test | Patient123! |

### Run the unit tests
```
mvn test
```

## Configuration
| Setting | Env variable | Default |
|---|---|---|
| JDBC URL | `DB_URL` | `jdbc:mysql://localhost:3306/appointment_scheduler?serverTimezone=America/Phoenix` |
| DB user | `DB_USERNAME` | `root` |
| DB password | `DB_PASSWORD` | `root` |
| HTTP port | `PORT` | `8080` |
| Default admin | `ADMIN_EMAIL` / `ADMIN_PASSWORD` | `admin@clinic.test` / `Admin123!` |
| Logging profile | `SPRING_PROFILES_ACTIVE` | not set (console + `logs/appointment-scheduler.log`); `cloud` on Azure |
| Loggly token | `LOGGLY_TOKEN` | empty (only used with the `cloud` profile) |
| Loggly tag | `LOGGLY_TAG` | `appointment-scheduler` |

On Azure these same variables are set on the Container App (`DB_PASSWORD` references a Container Apps secret), so no real passwords are stored in Git or in the Docker image.

## Deploy to Azure (Milestone 3)
The app runs as a Docker container on **Azure Container Apps** and uses **Azure Database for MySQL Flexible Server**.

> Why Container Apps instead of App Service? Our Azure for Students subscription has an App Service quota of 0 in every region (B1 and F1), and the quota request was denied. Container Apps uses a separate quota and runs the same Spring Boot JAR inside a container.

### 1. Database: Azure Database for MySQL Flexible Server
1. Azure portal → **Azure Database for MySQL flexible servers → Create** (Advanced create).
2. Resource group `rg-appointment-scheduler`, server `appt-scheduler-db-a2`, region **West US 2**, MySQL **8.4**, workload **Dev/Test**, compute **Burstable B1ms**, 20 GB (free student offer), MySQL authentication.
3. Networking: public access, check **Allow public access from any Azure service**, and **Add current client IP address**.
4. In MySQL Workbench, connect to `appt-scheduler-db-a2.mysql.database.azure.com:3306` with SSL set to **Require**, then run `database/appointment_scheduler.sql`.

### 2. Container image: build and push to Docker Hub
From the project folder (Docker Desktop running):
```
docker build --platform linux/amd64 -t ibearat82/appointment-scheduler:1.0 .
docker login
docker push ibearat82/appointment-scheduler:1.0
```
Optional local test against the Azure database:
```
docker run --rm -p 8080:8080 -e DB_URL="<jdbc url>" -e DB_USERNAME="<user>" -e DB_PASSWORD="<password>" ibearat82/appointment-scheduler:1.0
```

### 3. App: Azure Container App
1. Azure portal → **Container Apps → Create**: resource group `rg-appointment-scheduler`, name `appt-scheduler-a2`, region **West US 2**, new Consumption environment `cae-appointment-scheduler`.
2. Container: image source **Docker Hub**, public, `docker.io`, image `ibearat82/appointment-scheduler:latest`, 0.5 CPU / 1 Gi.
3. Ingress: enabled, accept traffic from anywhere, HTTP, target port **8080**.
4. **Security → Secrets**: add `db-password`.
5. **Containers → Environment variables**:

| Name | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://appt-scheduler-db-a2.mysql.database.azure.com:3306/appointment_scheduler?serverTimezone=America/Phoenix&sslMode=REQUIRED` |
| `DB_USERNAME` | MySQL admin user |
| `DB_PASSWORD` | Reference a secret → `db-password` |

6. **Scale**: min 0, max **1** replica (logins are stored in server memory).
7. Open the **Application Url** from the Overview page.

### Releasing a new version
Push to `main`. The GitHub Actions pipeline (below) builds, tests, and pushes a new image. If the deploy job is set up it also updates the Container App; otherwise update the image tag under **Containers** and **Save as a new revision**.

## DevOps (Milestone 4)

### Logging
- `MethodLoggingAspect` (Spring AOP) logs `Entering ...` and `Exiting ...` for every public method in `controller/`, `service/`, and every repository, with arguments (forms and entities shown by type only), result, and time in ms.
- `LoggingInterceptor` logs each web request in and out with its status.
- `logback-spring.xml`: on a laptop logs go to the console and `logs/appointment-scheduler.log`; with `SPRING_PROFILES_ACTIVE=cloud` they go to the console and Loggly.

**Loggly setup**
1. Create a free account at loggly.com. Under **Source Setup → Customer Tokens**, copy the token.
2. On the Container App: **Security → Secrets** add `loggly-token`; under **Containers → Environment variables** add `SPRING_PROFILES_ACTIVE=cloud` and `LOGGLY_TOKEN` as a reference to `loggly-token`. Save as a new revision.
3. Use the app, then open Loggly **Search** and filter on `tag:appointment-scheduler`.
4. Optional: save a search for `"WARN" OR "ERROR"` and create an **Alert** that emails the team.

### Availability monitoring (Uptime Robot)
- Public health URL: `https://appt-scheduler-a2.kindpond-56c86e8c.westus2.azurecontainerapps.io/actuator/health` returns `{"status":"UP"}` (it also checks the database).
- In Uptime Robot: **New monitor → HTTP(s)**, URL above, interval 5 minutes, alert contact = team email. Optionally add a keyword monitor for `"UP"`.

### Build pipeline (GitHub Actions)
`.github/workflows/build.yml` runs on every push and pull request to `main`:
1. **build**: JDK 21, `mvn -B verify` (compile + unit tests + JAR), JAR saved as a build artifact.
1. **docs** (Milestone 5, after build): `mvn -B javadoc:javadoc`, the JavaDoc site saved as the artifact `appointment-scheduler-javadoc`. It runs beside the docker job, so a docs problem never blocks a release.
2. **docker** (push to `main` only): builds the image and pushes `ibearat82/appointment-scheduler:latest` and `:<short commit id>` to Docker Hub.
3. **deploy** (only if `AZURE_CREDENTIALS` exists): `az containerapp update` to the new image.

Repository secrets (**Settings → Secrets and variables → Actions**): `DOCKERHUB_USERNAME`, `DOCKERHUB_TOKEN` (Docker Hub → Account settings → Personal access tokens, Read & Write), and optionally `AZURE_CREDENTIALS`, created with:
```
az ad sp create-for-rbac --name gh-appt-scheduler --role contributor \
  --scopes /subscriptions/<subscription-id>/resourceGroups/rg-appointment-scheduler --json-auth
```

## Code documentation (Milestone 5)
Every class, constructor, method, and field has a JavaDoc comment, including the entity and form getters/setters, private helpers, and the unit tests.

Generate the documentation site:
```
mvn javadoc:javadoc
```
Then open `target/reports/apidocs/index.html` (older Maven JavaDoc plugins write to `target/site/apidocs`). In Spring Tool Suite: right-click the project → **Run As → Maven build...** → goal `javadoc:javadoc`.

The pipeline also builds the site on every push: open the run on the **Actions** tab and download `appointment-scheduler-javadoc`.

## Refactoring (Milestone 5)
- Shared phone validation rule moved to `dto/FormPatterns` (used by registration and profile forms).
- Repeated "slot was just taken" message in `AppointmentService` replaced by one constant.
- Reschedule pages: duplicated form-filling and day-picking code in `AppointmentController` moved into `toBookingForm()` and `dayToShow()`.
- `HomeController` checks the admin role through the `Role` enum instead of a typed string.
- Leftover `saved` variables (from the hand-written logging removed in Milestone 4) and the unused `UserService.findAll()` removed.
- Four new unit tests for `TimeSlotService` (slot generation and deletion rules).
