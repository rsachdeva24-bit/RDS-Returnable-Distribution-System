<div align="center">
  <img src="web/public/rds-logo.png" alt="RDS Logo" width="180">

  <h1>Returnable Distribution System</h1>

  <p>Track. Account. Recover.</p>

  <p>A full-stack platform for returnable asset accountability and recovery.</p>
</div>

---

## Overview

RDS is an asset management platform designed to manage the circulation,
accountability and recovery of reusable industrial assets such as crates,
pallets, cylinders and containers.

The system provides organisations with visibility into asset distribution,
partner custody, outstanding quantities, overdue returns and financial exposure.

## The Problem

Reusable industrial assets frequently move between organisations and their
distribution partners. Without systematic tracking, delayed returns, damaged
assets and unaccounted inventory can lead to operational inefficiencies and
significant replacement costs.

RDS addresses this problem through centralised inventory accounting,
automated monitoring and structured recovery workflows.

## Core Features

- **Analytics Dashboard** — Inventory visibility, operational trends and recovery insights.
- **Asset Management** — Track available, outstanding, damaged and written-off quantities.
- **Partner Accountability** — Monitor partner custody and financial exposure.
- **Dispatch Management** — Record and monitor outgoing asset quantities.
- **Return Management** — Process asset returns and record damages.
- **Recovery Centre** — Identify overdue assets and manage recovery follow-ups.
- **Automated Monitoring** — Scheduled overdue detection and escalation.
- **Notifications** — Operational alerts and recovery updates.
- **Inventory Accounting** — Append-only movement records for traceable inventory balances.

## Technology Stack

| Layer | Technologies |
| --- | --- |
| Frontend | React, TypeScript, Vite |
| Visualisation | Recharts, Lucide React |
| Backend | Java 21, Spring Boot |
| Communication | REST API |
| Database | PostgreSQL 16 |
| Containerisation | Docker Compose |
| Build Management | Maven, npm |
| Legacy Client | JavaFX |

## System Architecture

```mermaid
flowchart TD
    A[React Web Application] --> B[Spring Boot REST API]
    B --> C[Application and Business Logic]
    C --> D[Inventory Movement Records]
    C --> E[Monitoring and Recovery]
    D --> F[(PostgreSQL)]
    E --> F
```

The backend centralises business logic, validation, inventory accounting
and database access. The frontend communicates with the backend through
REST endpoints.

## Repository Structure

```text
RDS/
├── backend/          Spring Boot application and tests
├── web/              React and TypeScript web application
├── desktop/          Legacy JavaFX implementation
├── docs/             Technical documentation
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- Java Development Kit 21
- Maven 3.9+
- Node.js and npm compatible with the installed Vite version
- Docker and Docker Compose

### 1. Start the database

```bash
docker compose up -d
```

### 2. Start the backend

```bash
mvn -pl backend spring-boot:run
```

### 3. Start the web application

In a separate terminal, from the repository root:

```bash
cd web
npm ci
npm run dev
```

Open http://localhost:5173 in your browser.

### Local Services

| Service | Address |
| --- | --- |
| Web application | localhost:5173 |
| Backend API | localhost:8080 |
| PostgreSQL | localhost:5433 |

The supplied configuration is intended for local development.
Replace default credentials and review security settings before any
production deployment.

## Testing

```bash
mvn -pl backend test
```

To validate the frontend build:

```bash
cd web
npm ci
npm run build
```

## Documentation

- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [System Architecture](docs/ARCHITECTURE.md)
- [API Documentation](docs/API_DOCUMENTATION.md)
- [Database Design](docs/DATABASE_DESIGN.md)
- [Demo Data](docs/DEMO_DATA.md)
- [Test Cases](docs/TEST_CASES.md)
- [Report Reference](docs/REPORT_REFERENCE.md)

## Contributors

- Divyansh Tripathi
- Raghav Sachdeva 

## Project Context

Developed as an academic Java software engineering project under the
formal title **Returnable Asset Accountability & Recovery System**.

---

<div align="center">
  <b>RDS — Returnable Distribution System</b>
  <p>Accountability across the asset lifecycle.</p>
</div>
