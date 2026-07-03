# BPSync

BPSync is a full-stack health monitoring project that combines dual wearable sensor modules, an Android client, a FastAPI backend, time-series storage, and blood-pressure inference from physiological signals.

The repository contains the active application stack for:

- Android monitoring and BLE control
- Backend APIs for auth, dashboard, reports, trends, and BLE ingestion
- Firmware for wrist and chest modules
- Database infrastructure with PostgreSQL and TimescaleDB
- ML assets used for blood-pressure prediction

## Repository Layout

```text
bpsync/
|- backend/        FastAPI backend, schemas, routers, services, tests
|- ble/            BLE data pipeline and shared processing logic
|- database/       Docker Compose and database schemas
|- docs/           Architecture notes, backend guide, firmware notes
|- firmware/       Wrist module, chest module, housing, sensor tests
|- mobile/android/ Main Android app
|- model_fused_resblock_bilstm1.keras
|- channel_stats_fused_resblock_bilstm1.pkl
```

## System Overview

BPSync is built around a dual-device BLE flow:

1. The wrist module streams PPG, IMU, and temperature data.
2. The chest module streams ECG data.
3. The Android app connects to both devices and manages measurement sessions.
4. The backend stores readings, generates dashboard/trend/report data, and supports ML-assisted blood-pressure workflows.

Key documentation:

- [Architecture workflow](docs/Architecture/workflow.md)
- [Backend integration guide](docs/Backend/backendGuide.md)
- [Dual-device BLE contract](docs/firmware/dual-device-ble-contract.md)
- [PlatformIO setup](docs/guides/platformio-setup.md)

## Main Components

### Android App

The active mobile client lives in `mobile/android/`.

Highlights:

- Jetpack Compose UI
- Retrofit-based API integration
- BLE connection and streaming workflow
- Dashboard, trends, reports, profile, notifications, pulse, and PPG screens

Build notes:

- Debug builds default to `http://10.0.2.2:8000/`
- Release builds default to `https://bpsyncbackend-production.up.railway.app/`
- You can override endpoints with Gradle properties such as `API_BASE_URL`, `DEBUG_API_BASE_URL`, and `PHONE_DEBUG_API_BASE_URL`

### Backend

The backend lives in `backend/` and exposes REST APIs for:

- authentication
- dashboard summaries
- historical readings
- trends and reports
- profile management
- BLE status and control

Tech stack:

- FastAPI
- SQLAlchemy
- PostgreSQL
- TimescaleDB
- TensorFlow / scikit-learn model integration

### Firmware

The firmware workspace in `firmware/` includes:

- `wrist_module/` for the wrist wearable
- `Chest_module/` for the chest wearable
- `sensor_test/` for sensor-level testing
- `housing/` for enclosure design assets

### Database

The `database/` directory contains the local development stack:

- PostgreSQL for transactional application data
- TimescaleDB for sensor streams and derived readings
- Docker Compose orchestration for local startup

## Quick Start

### 1. Clone the repository

```powershell
git clone https://github.com/kardelena0057-creator/BPsync.git
cd BPsync
```

### 2. Start backend and databases with Docker

```powershell
cd database
docker compose up -d --build
```

After startup:

- API root: `http://localhost:8000/`
- Swagger UI: `http://localhost:8000/docs`

### 3. Run backend without Docker

```powershell
cd backend
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
Copy-Item .env.example .env
cd ..
uvicorn backend.main:app --reload --host 0.0.0.0 --port 8000
```

### 4. Run the Android app

Open `mobile/android/` in Android Studio and run the `app` module.

If you are testing against a local backend:

- emulator: keep the default `DEBUG_API_BASE_URL=http://10.0.2.2:8000/`
- physical device: provide `PHONE_DEBUG_API_BASE_URL=http://YOUR_LOCAL_IP:8000/`

Example:

```powershell
cd mobile/android
./gradlew.bat :app:assembleDebug -PDEBUG_API_BASE_URL=http://10.0.2.2:8000/
```

### 5. Firmware setup

See:

- [PlatformIO setup guide](docs/guides/platformio-setup.md)
- [Wrist firmware notes](docs/firmware/wrist-module-firmware.md)
- [Dual-device BLE contract](docs/firmware/dual-device-ble-contract.md)

## Development Notes

- `mobile/android/` is the tracked Android application in this repository.
- `mobile/FinalApp/`, `mobile/Staj_proje/`, and `mobile/Staj_proje2/` are intentionally excluded from source control for this published repository snapshot.
- The included `.keras` model file is part of the project and remains under Git because it is below GitHub's single-file size limit.

## Useful Commands

### Android compile check

```powershell
cd mobile/android
./gradlew.bat :app:compileDebugKotlin
```

### Backend tests

```powershell
cd backend
pytest tests -v
```

### Repository status

```powershell
git status
git branch -a
```

## Documentation Index

- [Backend README](backend/README.md)
- [Backend guide](docs/Backend/backendGuide.md)
- [Architecture workflow](docs/Architecture/workflow.md)
- [Developer task history](docs/dev-tasks.md)
- [Firmware docs](docs/firmware/)

## Project Status

This repository is an actively iterated development codebase that brings together mobile, backend, firmware, and ML work in one place. Historical development branches are preserved in git so implementation milestones can be traced across the project timeline.
