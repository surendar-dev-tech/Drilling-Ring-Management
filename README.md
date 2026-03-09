# Drilling Rig Production & Diesel Management System

Production-ready full-stack application to automate manual calculations for drilling rigs and diesel tracking.

## Tech Stack

- **Backend:** Spring Boot (Java 17), Spring Data JPA, MariaDB, Maven
- **Frontend:** Angular 17
- **API:** REST

## Quick Start

### Database

Create a MariaDB database and user:

```sql
CREATE DATABASE drilling_rig_db;
CREATE USER 'drilling'@'localhost' IDENTIFIED BY 'drilling';
GRANT ALL ON drilling_rig_db.* TO 'drilling'@'localhost';
FLUSH PRIVILEGES;
```

Update `backend/src/main/resources/application.yml` with your DB URL, username, and password.

### Backend

```bash
cd backend
mvn spring-boot:run
```

Runs at **http://localhost:8080**. API base path: **/api**.

### Frontend

```bash
cd frontend
npm install
npm start
```

Runs at **http://localhost:4200**. Proxy forwards `/api` to the backend.

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST   | /api/rigs | Create rig |
| GET    | /api/rigs | List rigs |
| POST   | /api/machines | Create machine |
| GET    | /api/machines | List machines |
| GET    | /api/machines/rig/{rigId} | Machines by rig |
| POST   | /api/daily-entry | Create daily entry (calculations run automatically) |
| GET    | /api/daily-entry/{id} | Get daily entry with calculated values |
| GET    | /api/daily-entry?date=yyyy-MM-dd | Entries by date |
| GET    | /api/reports/daily?date=yyyy-MM-dd | Daily production report |
| GET    | /api/reports/monthly?year=&month= | Monthly summary |
| GET    | /api/reports/rig/{rigId}?limit=30 | Rig performance report |

## Business Calculations (automatic on daily entry save)

- **Running hours** = current meter − previous meter (per machine)
- **Machine HSD** = running hours × RPM multiplier (Hitachi / Atlas)
- **Consumed HSD** = sum of machine HSD
- **Available HSD** = previous HSD + new HSD
- **Balance HSD** = available − consumed
- **UM HSD** = consumed − balance
- **Cumulative:** UM meter, OB meter, coal meter, cumulative HSD from previous day + today values

## Project Structure

```
backend/
  src/main/java/com/drilling/
    controller/   # REST controllers
    service/      # Business logic & calculations
    repository/   # JPA repositories
    entity/       # JPA entities
    dto/          # Request/response DTOs
    config/       # CORS, exception handler

frontend/
  src/app/
    pages/        # Dashboard, Daily Entry, Rigs, Machines, Reports
    services/     # API client services
    models/       # TypeScript interfaces
```

## Pages

- **Dashboard** – Date selector, today’s total meter, diesel consumed, holes, remaining diesel, and entries table.
- **Daily Entry** – Form for date, rig, meters, HSD, RPM; saved entry returns calculated values.
- **Rig Management** – Add and list rigs.
- **Machine Management** – Add machines and assign to rigs.
- **Reports** – Daily production, monthly summary, rig performance.
