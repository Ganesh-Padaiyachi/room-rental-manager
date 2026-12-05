# Paying Guests Manager

Spring Boot + React application to manage 8 paying-guest rooms: deposits (installments & returns), monthly rent, electricity (including sub-meter splits), stay dates, and historical guests.

Data model mirrors your Apple Numbers workbook **Paying guests.numbers** (`Rents` + `Paying Guests` sheets). Sample data from your spreadsheet is loaded on first startup.

## Prerequisites

- Java 25+
- Maven 3.9+
- Node.js 18+

## Run locally

### Easy start / stop (Mac)

From the project folder:

```bash
cd ~/Projects/room-rental-manager

./start.sh    # starts backend (8080) + frontend (5173) in background
./status.sh   # check if they're running
./stop.sh     # stop both
```

Then open **http://localhost:5173**

### Access from your phone (same Wi‑Fi)

1. Start the app on your Mac: `./start.sh`
2. Find your Mac’s IP (Wi‑Fi):
   ```bash
   ipconfig getifaddr en0
   ```
   Example output: `192.168.1.42`
3. On your phone’s browser, open:
   ```
   http://192.168.1.42:5173
   ```
   (use your Mac’s IP instead of `192.168.1.42`)

Both Mac and phone must be on the **same Wi‑Fi**. If it doesn’t load, check **System Settings → Network → Firewall** and allow incoming connections for Terminal/Java/Node, or temporarily disable the firewall to test.

After changing network settings, restart: `./stop.sh && ./start.sh`

Logs are written to `.run/backend.log` and `.run/frontend.log`.

### Manual start (two terminals)

**Terminal 1 — backend (port 8080)**

```bash
cd backend
mvn spring-boot:run
```

H2 database file: `backend/data/guestrooms.mv.db`

H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./data/guestrooms`)

To reload seed data, delete the `backend/data` folder and restart (only runs when DB is empty).

**If you see schema errors** (`MONTHLY_RECORDS not found`, `Constraint already exists`, etc.):

1. Stop the backend (Ctrl+C).
2. Reset the database:
   ```bash
   cd backend && ./reset-db.sh
   ```
   Or manually: `rm -rf backend/data`
3. Start again with `mvn spring-boot:run`.

Schema is managed by Flyway (`db/migration/V1__init_schema.sql`), not Hibernate auto-DDL, so a clean `data` folder avoids duplicate-constraint issues.

### Import data from your Numbers file

After the backend is running, sync rent & electricity from `Paying guests.numbers`:

```bash
python3 -m venv /tmp/numbers-venv   # once
/tmp/numbers-venv/bin/pip install numbers-parser
/tmp/numbers-venv/bin/python3 backend/scripts/import_from_numbers.py
```

Re-run anytime you update the Numbers sheet — existing months are upserted, not duplicated.

### 2. Frontend (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173

## Features

| Screen | Purpose |
|--------|---------|
| **Dashboard** | Active guests, deposit status, current month rent/electricity |
| **Rent Matrix** | Spreadsheet-style monthly rent & electricity per room |
| **Stay detail** | Add deposit payments/returns/deductions; record monthly rent & elec with sub-meter units |
| **Room directory** | Contacts per room (from Paying Guests sheet) |
| **History** | Left guests + cancelled agreements |

## API (REST)

- `GET /api/dashboard` — active stays summary
- `GET /api/matrix?fromYear=2025&fromMonth=10&toYear=2026&toMonth=7`
- `GET/POST/PUT /api/stays` — guest stays
- `GET/POST /api/stays/{id}/deposits`
- `PUT /api/monthly` — upsert monthly rent/electricity record
- `GET /api/contacts`, `GET /api/cancelled`

## Configuration

`backend/src/main/resources/application.properties`:

- `app.seed-on-startup=true` — load sample data when DB is empty
- Change datasource to PostgreSQL for production use

## Project structure

```
room-rental-manager/
  backend/     Spring Boot 3, JPA, H2
  frontend/    React + Vite + TypeScript
```
