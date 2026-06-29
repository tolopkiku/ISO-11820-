# ISO 11820 Building Material Non-Combustibility Test Simulator

> **Version:** 1.0.0  
> **Language:** Java 17  
> **Build System:** Maven  
> **Standard:** ISO 11820:2022 — Reaction to fire tests for building products — Non-combustibility test

---

## Table of Contents

- [Overview](#overview)
- [ISO 11820 Standard Summary](#iso-11820-standard-summary)
- [Project Structure](#project-structure)
- [Architecture](#architecture)
- [Features](#features)
- [Dependencies](#dependencies)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
- [Usage Guide](#usage-guide)
- [Database Schema](#database-schema)
- [Report Generation](#report-generation)
- [License](#license)

---

## Overview

This project is a desktop simulator for the ISO 11820:2022 non-combustibility test. Instead of using physical hardware (furnace, thermocouples, data acquisition cards), the application simulates the entire test procedure in software. It models furnace heating, sample temperature response, temperature drift, and mass loss — all through a physics-informed simulation engine — and produces compliance verdicts, CSV/Excel/PDF reports, and real-time charts.

The application is built with Java Swing for the UI, SQLite for data persistence, and JFreeChart for live temperature charts.

---

## ISO 11820 Standard Summary

The ISO 11820:2022 standard defines a test method for determining the non-combustibility of homogeneous building products. The test procedure:

1. A cylindrical furnace is preheated to **750 °C**.
2. A cylindrical specimen of the building material is inserted into the furnace.
3. Over the test duration, three parameters are measured:
   - **Furnace temperature stability** — must remain within 745–755 °C
   - **Sample surface temperature rise (ΔTf)** — the maximum temperature increase of the sample surface
   - **Mass loss** — percentage of weight lost during the test
4. Flame phenomena are observed — whether sustained flaming occurs and for how long.

### Pass Criteria

A material is classified as **non-combustible** when **all three** conditions are met:

| Parameter | Limit |
|-----------|-------|
| Sample temperature rise (ΔTf) | ≤ 50 °C |
| Mass loss | ≤ 50% |
| Flame duration | < 5 seconds |

---

## Project Structure

```
ISO11820Simulator-Java/
├── pom.xml                          # Maven build configuration
├── javac_args.txt                   # Manual javac compilation arguments
├── Data/
│   └── ISO11820.db                  # SQLite database (test data, users, calibration)
├── ISO11820/
│   ├── Reports/                     # Generated Excel/PDF reports
│   └── TestData/                    # Per-test CSV sensor data
├── logs/
│   └── iso11820.log                 # Application logs
├── src/
│   └── main/
│       ├── java/com/iso11820/
│       │   ├── Main.java            # Application entry point
│       │   ├── data/
│       │   │   └── DbHelper.java    # SQLite database layer (CRUD operations)
│       │   ├── models/
│       │   │   ├── Apparatus.java           # Furnace device model
│       │   │   ├── CalibrationRecord.java   # Calibration data record
│       │   │   ├── MasterMessage.java       # System event log message
│       │   │   ├── Operator.java            # User/operator model
│       │   │   ├── ProductMaster.java       # Product/sample model
│       │   │   ├── Sensor.java              # Sensor configuration
│       │   │   └── TestMaster.java          # Test record (core entity, 40+ fields)
│       │   ├── services/
│       │   │   ├── AppContext.java          # Singleton application context
│       │   │   ├── DaqWorker.java           # Data acquisition worker (800ms timer)
│       │   │   ├── DataBroadcastEvent.java  # Event DTO for sensor data to UI
│       │   │   ├── ExportService.java       # CSV/Excel/PDF report generation
│       │   │   ├── SensorSimulator.java     # Physics-based sensor simulation engine
│       │   │   └── TestController.java      # State machine + timing + termination logic
│       │   └── ui/
│       │       ├── LoginFrame.java          # Login screen (admin/experimenter roles)
│       │       ├── MainFrame.java           # Main UI (3 tabs)
│       │       ├── NewTestDialog.java       # New test creation dialog
│       │       └── PhenomenonDialog.java    # Post-test phenomenon recording dialog
│       └── resources/
│           ├── config.properties            # Application configuration
│           └── logback.xml                  # Logging configuration
```

---

## Architecture

### Layered Architecture

The project follows a clean three-layer architecture:

```
┌──────────────────────────────────────────────┐
│             Presentation Layer                │
│  LoginFrame / MainFrame / NewTestDialog       │
│  PhenomenonDialog                             │
│  (Java Swing, absolute positioning)            │
├──────────────────────────────────────────────┤
│              Service Layer                     │
│  AppContext (singleton)                        │
│  TestController (state machine)                │
│  DaqWorker (800ms timer)                       │
│  SensorSimulator (physics engine)              │
│  ExportService (report generation)             │
├──────────────────────────────────────────────┤
│               Data Layer                       │
│  DbHelper (SQLite via JDBC)                   │
│  Models (POJOs)                               │
└──────────────────────────────────────────────┘
```

### Design Patterns

| Pattern | Implementation | Purpose |
|---------|---------------|---------|
| **Singleton** | `AppContext` | Thread-safe global application state |
| **Observer / Event-Driven** | `DaqWorker` → `Consumer<DataBroadcastEvent>` → `MainFrame` | Real-time UI updates from sensor data |
| **State Machine** | `TestController` (6 states) | Test lifecycle management |

### State Machine

The `TestController` implements a six-state finite state machine for the test lifecycle:

```
Idle ──→ Preparing ──→ Ready ──→ Recording ──→ Complete
                                      │              │
                                      ▼              │
                                  (manual stop)      │
                                      │              │
                                      └──────→ Cooling
                                                  │
                                                  ▼
                                                Idle
```

| State | Description |
|-------|-------------|
| `Idle` | Initial state, no test running |
| `Preparing` | Furnace heating up toward 750 °C |
| `Ready` | Temperature stable at 745–755 °C, ready to insert sample |
| `Recording` | Sample inserted, recording temperature data |
| `Complete` | Test finished (termination criteria met or manual stop) |
| `Cooling` | Cooling down after stop |

### Simulation Engine

`SensorSimulator` models five temperature channels:

| Channel | Symbol | Description | Range |
|---------|--------|-------------|-------|
| 0 | Tf1 | Furnace temperature 1 | Ambient → 750 °C |
| 1 | Tf2 | Furnace temperature 2 | Ambient → 750 °C |
| 2 | Ts | Sample surface temperature | Lagged behind furnace |
| 3 | Tc | Sample center temperature | Lagged behind surface |
| 16 | TCal | Calibration temperature | Ambient |

**Physics model:**
- **Idle:** All temperatures at ambient (~25 °C) with small noise
- **Preparing:** Furnace temperatures rise at configured rate (default 2.0 °C/s) toward 750 °C; sample temperatures lag (surface at 95% of furnace, center at 85%)
- **Ready:** Furnace held at 750 °C with noise; stability check via linear regression
- **Recording:** Furnace held at 750 °C; sample temperatures slowly converge to furnace temperature
- **Cooling:** All temperatures decay toward ambient

**Drift calculation:** Uses Apache Commons Math `SimpleRegression` on the last 600 furnace temperature readings to compute the temperature drift rate.

---

## Features

### 1. User Authentication
- Two predefined roles: `admin` (full access) and `experimenter` (operator access)
- Default passwords: `123456` for both roles
- Role-based access control via radio button selection in login screen

### 2. Test Management
- **New Test Creation** — Input product ID, name, specification, dimensions, ambient temperature/humidity, pre-test weight, and test duration mode (standard 60 min or custom)
- **Test Lifecycle** — Start heating → Stop heating → Start recording → Stop recording
- **Automatic Termination** — Standard mode auto-ends when temperature drift stabilizes below 2.0 °C/10min (checked every 60s after 300s), or at 600s mark

### 3. Real-Time Monitoring
- **Live temperature display** — Five color-coded temperature cards:
  - 🟠 Furnace temperatures (Tf1, Tf2)
  - 🔵 Sample surface temperature (Ts)
  - 🟢 Sample center temperature (Tc)
  - 🟡 Calibration temperature (TCal)
- **Real-time charts** — Two JFreeChart XY plots with dark theme:
  - Furnace Temperature chart (Tf1, Tf2)
  - Sample Temperature chart (Ts, Tc)
- **System message log** — Time-stamped event messages streamed in real time
- **Adjustable heating rate** — Slider control (0.5–10.0 °C/s) dynamically adjusts simulation

### 4. Phenomenon Recording
After test completion, the `PhenomenonDialog` captures:
- Post-test weight (for mass loss calculation)
- Flame occurrence (checkbox)
- Flame onset time and duration
- Free-text memo

### 5. History Query
- Query past tests by date range, product ID, and operator
- Results displayed in a sortable table
- Double-click a row to view detailed test results and verdict

### 6. Equipment Calibration
- Dedicated calibration tab
- Live calibration temperature channel display
- Manual recording of calibration data points
- Calibration history table

### 7. Report Generation
Three export formats (see [Report Generation](#report-generation) for details):
- **CSV** — Raw time-series sensor data
- **Excel (.xlsx)** — Three-sheet workbook with embedded chart
- **PDF** — Single-page report with Chinese font support

---

## Dependencies

| Dependency | Version | Purpose |
|-----------|---------|---------|
| [SQLite JDBC](https://github.com/xerial/sqlite-jdbc) | 3.45.3.0 | Embedded database |
| [JFreeChart](https://www.jfree.org/jfreechart/) | 1.5.5 | Real-time temperature charting |
| [Apache POI (poi-ooxml)](https://poi.apache.org/) | 5.2.5 | Excel report generation |
| [Apache PDFBox](https://pdfbox.apache.org/) | 3.0.2 | PDF report generation |
| [Apache Commons Math](https://commons.apache.org/proper/commons-math/) | 3.6.1 | Linear regression for drift calculation |
| [Jackson Databind](https://github.com/FasterXML/jackson) | 2.17.2 | JSON processing |
| [SLF4J](https://www.slf4j.org/) + [Logback](https://logback.qos.ch/) | 2.0.13 / 1.5.6 | Logging framework |

---

## Configuration

The application is configured via `src/main/resources/config.properties`:

```properties
# Database
db.type=sqlite
db.path=Data/ISO11820.db

# Hardware (simulated)
hw.constant_power=2048
hw.pid_target=750
hw.protocol=modbus_rtu

# Simulation parameters
simulation.enabled=true
simulation.initial.furnace_temp=25
simulation.target.furnace_temp=750
simulation.heating_rate=2.0
simulation.temperature_fluctuation=0.5
simulation.stability_threshold=3.0

# File storage
storage.base=./ISO11820
storage.testdata=./ISO11820/TestData

# Reports
report.output=./ISO11820/Reports
report.pdf.enabled=true
```

---

## Getting Started

### Prerequisites

- **JDK 17** or later
- **Maven 3.8+** (or use `javac_args.txt` for manual compilation)

### Build & Run with Maven

```bash
# Navigate to the project directory
cd ISO11820Simulator-Java

# Compile
mvn compile

# Run the application
mvn exec:java -Dexec.mainClass="com.iso11820.Main"
```

### Build & Run Manually (without Maven)

```bash
# Compile
javac @javac_args.txt

# Run
java -cp "target/classes;lib/*" com.iso11820.Main
```

### Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Administrator | `admin` | `123456` |
| Experimenter | `experimenter` | `123456` |

---

## Usage Guide

### Running a Test

1. **Login** — Select your role and enter credentials.
2. **Create a New Test** — Click "New Test" and fill in product details:
   - Product ID, name, specification
   - Sample dimensions (diameter, height)
   - Ambient temperature and humidity
   - Pre-test weight
   - Test duration mode (Standard 60 min or Custom)
3. **Start Heating** — Click "Start Heating" to begin furnace warm-up. The furnace temperature rises toward 750 °C at the configured rate.
4. **Wait for Ready** — The system automatically checks stability. When the furnace temperature is stable at 745–755 °C, the state changes to "Ready."
5. **Start Recording** — Click "Start Recording" to begin the test. Sensor data is recorded every 800 ms.
6. **Monitor** — Watch the real-time temperature charts and system messages. The test will auto-terminate when drift stabilizes, or you can stop it manually.
7. **Record Phenomena** — After the test completes, enter post-test weight, flame observations, and memo.
8. **View Results** — The verdict (Pass/Fail) is displayed. Export reports in CSV, Excel, or PDF format.

### Querying History

1. Switch to the **History Query** tab.
2. Set date range, product ID, and/or operator filters.
3. Click "Query" to view matching test records.
4. Double-click a row to view detailed results and export options.

### Calibration

1. Switch to the **Equipment Calibration** tab.
2. View the live calibration temperature channel.
3. Click "Record" to save a calibration data point.
4. View calibration history in the table below.

---

## Database Schema

The SQLite database (`Data/ISO11820.db`) contains the following tables:

### `operators`
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Operator ID |
| username | TEXT | Login username |
| password | TEXT | Login password |
| role | TEXT | `admin` or `experimenter` |
| full_name | TEXT | Display name |

### `apparatus`
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Apparatus ID |
| name | TEXT | Device name |
| model | TEXT | Device model |
| serial_number | TEXT | Serial number |
| calibration_date | TEXT | Last calibration date |

### `productmaster`
| Column | Type | Description |
|--------|------|-------------|
| productId | TEXT PK | Product identifier |
| productName | TEXT | Product name |
| specification | TEXT | Product specification |
| diameter | REAL | Sample diameter (mm) |
| height | REAL | Sample height (mm) |

### `testmaster`
The core test record table with 40+ columns including:
- Test ID, product ID, operator
- Sample dimensions, pre/post weight, mass loss
- Ambient conditions
- Temperature readings (Tf1, Tf2, Ts, Tc)
- ΔTf, drift values
- Flame observations
- Duration, verdict, timestamp

### `sensors`
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Sensor ID |
| channel | INTEGER | Channel number (0, 1, 2, 3, 16) |
| type | TEXT | Sensor type |
| name | TEXT | Sensor name (Tf1, Tf2, Ts, Tc, TCal) |

### `CalibrationRecords`
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Record ID |
| channel | INTEGER | Calibration channel |
| temperature | REAL | Measured temperature |
| timestamp | TEXT | Recording time |

---

## Report Generation

### CSV Report
- Raw time-series data: timestamp, Tf1, Tf2, Ts, Tc, TCal
- Saved to `ISO11820/TestData/{productId}/{testId}/sensor_data.csv`

### Excel Report (.xlsx)
- **Sheet 1 — Test Info:** Product details, test parameters, results, verdict
- **Sheet 2 — Temperature Data:** Full time-series data table
- **Sheet 3 — Temperature Chart:** Embedded JFreeChart PNG image of temperature curves

### PDF Report
- Single-page formatted report
- Chinese font support (auto-detects SimHei, KaiTi, Microsoft YaHei, or SimSun from Windows font directory)
- Saved to `ISO11820/Reports/`

### Verdict Logic

The `ExportService.getVerdict()` method applies the ISO 11820 pass criteria:

```java
boolean pass = deltaTf <= 50
            && lostWeightPer <= 50
            && flameDuration < 5;
```

---

## Technical Notes

### Data Acquisition
- The `DaqWorker` runs on an **800 ms timer** (via `ScheduledExecutorService`)
- On each tick, it updates the simulator, checks state transitions, records data if in Recording state, and broadcasts a `DataBroadcastEvent` to the UI

### UI Implementation
- Built with Java Swing using absolute positioning (`setLayout(null)`)
- Temperature cards use custom `JPanel` rendering with color-coded backgrounds
- Charts use JFreeChart with a dark theme for visual clarity

### Thread Safety
- `AppContext` uses double-checked locking for thread-safe singleton initialization
- Database operations use `synchronized` blocks in `DbHelper`
- UI updates are dispatched to the Swing Event Dispatch Thread via `SwingUtilities.invokeLater()`

### Logging
- SLF4J + Logback configured in `logback.xml`
- Logs written to `logs/iso11820.log`
- Console output at INFO level

---

## Known Limitations

1. **No unit tests** — The project currently has no automated test coverage.
2. **Absolute positioning** — The UI uses `setLayout(null)` with hardcoded bounds, making it non-responsive to window resizing.
3. **Embedded database** — SQLite is not suitable for multi-user concurrent access.
4. **Chinese-only UI** — All labels, messages, and comments are in Chinese.
5. **Simulation-only** — The application does not interface with real hardware; it is purely a simulator.

---

## License

This project is an academic/educational tool. License information is not specified.