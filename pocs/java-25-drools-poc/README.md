# Triage Desk: emergency room decisions with Drools

A Java 25 service plus a React UI that decides how urgent an emergency room patient is. A triage nurse enters the patient's vital signs and main complaint. Drools 10.2.0 rules then decide four things: the priority color, how long the patient can safely wait, which care area they go to, and which clinical alerts to start. Every decision lists the reasons and the rules that fired, in order, so a clinician can check why the engine decided what it did.

## How it Works?

1. The UI posts the patient (age, complaint, AVPU consciousness, heart rate, blood pressure, breathing, oxygen, temperature, pain) to `POST /api/triage`.
2. `TriageController` validates the JSON with Bean Validation and builds a `Patient` record.
3. `DroolsTriageEngine` opens a fresh `KieSession` from a `KieBase` compiled once at startup.
4. Stage 1, `triage.drl`: 17 rules match the `Patient` fact and call `assessment.escalate(priority, reason)`. The priority only moves up, never down, and every reason is kept.
5. Stage 2, `routing.drl`: the `Assessment` is inserted as a fact and 5 routing rules pick exactly one care area.
6. An `AgendaEventListener` records each fired rule name in order, and `System.nanoTime` measures the whole Drools run (new session, both stages, dispose) in milliseconds.
7. `TriageService` stamps the decision with an injected `Clock` and `IdGenerator` and saves it to Postgres.
8. The UI shows the decision, the waiting queue (most urgent first, then by arrival) and the rule catalog read from the `KieBase`.

## Architecture

![Architecture](docs/architecture.svg)

## Features

* Five priority levels (Immediate 0 min, Very urgent 10 min, Urgent 60 min, Standard 120 min, Non urgent 240 min), so every patient gets a maximum safe wait.
* Highest rule wins and all reasons are kept, so a low pain score never hides low oxygen.
* Clinical alerts (cardiac pathway, stroke protocol, sepsis screen, isolation) start the right protocol early.
* Care area routing as a second rule stage, so children, adults and immediate patients go to the right place.
* Fired rules in order on every decision, so the result can be checked rule by rule.
* Click any rule (in the catalog or in a decision's fired list) to see its DRL source with real file line numbers and syntax colors, so the clinician reads the exact rule that fired.
* Drools time in ms on every decision and in the queue, so rule performance is visible per patient.
* Waiting queue with counts per priority, so the nurse sees who is next.
* Rule catalog built from the `@description` metadata in the DRL files, so the documentation cannot drift from the rules.
* One click patient presets on the form to fill typical cases quickly.

## Stack

* Java 25: records and enums model patients and decisions.
* Spring Boot 4.2.0 (Web MVC on virtual threads): REST API with validation and `ProblemDetail` errors.
* Drools 10.2.0 (`drools-core`, `drools-compiler`, `drools-mvel`, `drools-xml-support`): the rules engine that makes the decision.
* Spring Data JDBC with `JdbcAggregateTemplate` and HikariCP: persistence without an ORM.
* Postgres 17 in Podman: stores decisions, with `text[]` columns for reasons, alerts and fired rules.
* Bun 1.4, Vite 8, TypeScript 7, React 19.3: the UI build and runtime.
* TanStack Router, Query, Form and Table: routing, server state, the patient form and the tables.

## Contracts / APIs

| Method | Path | What it does |
|---|---|---|
| POST | `/api/triage` | Runs the rules for one patient and saves the decision |
| GET | `/api/triage` | Latest decisions (limit set by `triage.history-limit`, 50 by default) |
| GET | `/api/triage/stats` | Count of decisions per priority |
| GET | `/api/rules` | Every rule in the KieBase with its stage, description, file, start line and DRL source |

Request for `POST /api/triage`:

```json
{
  "name": "Maria", "age": 62, "complaint": "CHEST_PAIN", "consciousness": "ALERT",
  "heartRate": 104, "systolicBp": 135, "respiratoryRate": 22,
  "oxygenSaturation": 95, "temperature": 36.9, "painScore": 7
}
```

Response:

```json
{
  "id": "2d152e06-774a-4457-bf4f-237720e63bad", "patientName": "Maria", "age": 62,
  "complaint": "CHEST_PAIN", "priority": "ORANGE", "priorityLabel": "Very urgent",
  "maxWaitMinutes": 10, "careArea": "MAJORS",
  "reasons": ["Chest pain at age 62 needs an ECG within 10 minutes", "Moderate pain 7/10", "Complaint CHEST_PAIN needs a doctor review"],
  "alerts": ["CARDIAC_PATHWAY"],
  "firedRules": ["Cardiac chest pain", "Moderate pain", "Standard assessment", "Route to majors"],
  "engineMillis": 0.86,
  "createdAt": "2026-12-11T04:19:46.516356Z"
}
```

Invalid input returns `400` with a `ProblemDetail` body and a `fields` map, for example `{"fields": {"name": "must not be blank", "age": "must be less than or equal to 120"}}`.

Values: `complaint` is one of `CHEST_PAIN, BREATHING, STROKE_SYMPTOMS, FEVER, TRAUMA, ABDOMINAL_PAIN, MINOR_INJURY, OTHER`. `consciousness` is one of `ALERT, VOICE, PAIN, UNRESPONSIVE`.

## Key data structures and design decisions

* `Patient` is a Java record used directly as a Drools fact. Drools 10 reads record accessors in DRL constraints.
* `Assessment` is the only mutable object. It is a `global` in stage 1 and a fact in stage 2. The two `fireAllRules` calls avoid `modify` loops and `lock-on-active` tricks: triage rules never match the assessment, and routing rules only see the final priority.
* `escalate` keeps the most urgent priority (lowest enum ordinal) and appends every reason, so rule order does not change the result.
* Two DRL packages (`triage`, `routing`) live in `src/main/resources/rules/`. The `KieBase` is built once with `KieFileSystem` and a build error stops the app at startup (`RulesCompilationException`).
* `KieBase` is shared and thread safe. Each request gets its own `KieSession`, disposed in `finally`.
* `TriageEngine` and `DecisionStore` are interfaces, so `TriageServiceTest` runs with a fake store, a fixed clock and a fixed id.
* Rule descriptions come from DRL `@description` metadata. Drools 10 stores it under the key `org.kie.api.definition.type.Description`.
* `RuleSources` reads each DRL file from the classpath and cuts it from the `rule "Name"` line to its `end` line, keeping the real start line. A rule without `end`, or a KieBase rule without source, stops the app at startup.
* The UI highlighter (`frontend/src/features/rules/highlight.ts`) is a small hand written tokenizer for DRL keywords, annotations, strings, numbers, `$` variables, types and operators. No highlighting library.
* `engineMillis` is wall time around the Drools work only, not HTTP or database time. The first call after startup is slower (about 30 ms) because the JVM is cold. Warm calls take about 1 to 3 ms.
* Logs go through `AppLogger` as JSON (logstash format) with service, correlation id and request path. `CorrelationIdFilter` reads or creates `X-Correlation-Id`, and the UI sends one per browser session.

## How to run

Needs Java 25 or newer, Maven, Bun, Podman and podman-compose.

```bash
./scripts/setup.sh
./scripts/build-all.sh
./scripts/start-all.sh
./scripts/ui.sh
./scripts/test-all.sh
./scripts/stop-all.sh
```

Tests: 26 backend tests (20 rule tests on the real Drools engine, 3 rule source tests, 3 service tests) and 17 frontend tests (queue order, labels, payload parsing and the DRL highlighter).

## Printscreens

### Triage a patient, empty form

![Empty triage form](printscreens/01-triage-empty.png)

The form opens with the four preset buttons and no decision yet.

### Immediate decision

![Red decision](printscreens/02-triage-decision-red.png)

A 71 year old with oxygen at 86%, breathing at 32 per minute and fever. Drools decided in under 3 ms. Seven rules fire, and each one links to its code. Critical hypoxia and respiratory distress make it RED with no wait, the sepsis screen and isolation alerts start, and the routing rule sends the patient to resuscitation.

### Very urgent decision

![Orange decision](printscreens/03-triage-decision-orange.png)

Chest pain at 62 starts the cardiac pathway. The priority is ORANGE (10 minutes) and the patient goes to majors.

### Waiting queue

![Waiting queue](printscreens/04-waiting-queue.png)

The top row counts decisions per priority. The table is sorted most urgent first, then by arrival time. The Drools time column shows the ms each decision took, with the cold first call at about 34 ms. The child with fever goes to pediatrics, and the sprained ankle goes to fast track with a 4 hour wait.

### Rule catalog

![Rule catalog](printscreens/05-rule-catalog.png)

The 22 rules read live from the `KieBase`: 17 in `triage.drl` and 5 in `routing.drl`, each with the `@description` from the DRL file.

### Rule source

![Rule source](printscreens/06-rule-source.png)

Clicking "Sepsis screen" in the fired rules list opens the catalog with that rule selected. The panel shows `rules/triage.drl` lines 71 to 78 with line numbers and syntax colors: keywords, the `@description` annotation, strings, numbers, the `$p` variable and types.

## Scripts

All scripts live in `scripts/` and run from any directory of the repository.

| Script | What it does |
|---|---|
| `./scripts/setup.sh` | Installs dependencies and pulls the Postgres image |
| `./scripts/build-all.sh` | Builds every part of the app |
| `./scripts/build-backend.sh` | Builds the backend jar |
| `./scripts/build-frontend.sh` | Builds the frontend |
| `./scripts/start-all.sh` | Starts Postgres, backend and frontend and prints the full link of each one |
| `./scripts/status.sh` | Shows every service port as UP or DOWN |
| `./scripts/test-all.sh` | Runs every test suite |
| `./scripts/unit-test.sh` | Runs the backend and frontend unit tests and fails when 0 tests ran |
| `./scripts/ui.sh` | Opens the UI in the browser |
| `./scripts/stop-all.sh` | Stops every service |
| `./scripts/sql-console.sh` | Opens psql on the database |

Ports are declared in `scripts/ports.env`: Postgres 5433, backend 8085 (`http://localhost:8085/api`), frontend 5175 (`http://localhost:5175`).
