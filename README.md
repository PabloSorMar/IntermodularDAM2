# VulnFollowUp

**Defensive Vulnerability Management and Prioritization Platform**  
*2nd-Year Cross-Module Project (CFGS Desarrollo de Aplicaciones Multiplataforma · DAM · 2026–2027)*

---

## Overview

**VulnFollowUp** is a defensive internal tool designed for a small IT services company working with financial-sector clients subject to **Regulation (EU) 2022/2554 (DORA)**. It helps teams register IT assets, link third-party ICT providers, track vulnerabilities with **CVSS Base v3.1 / v4.0** scoring, manage remediation lifecycles, and produce audit evidence.

> **Responsible Use Notice:** VulnFollowUp is strictly a defensive management platform. It never scans networks, exploits vulnerabilities, or interacts with third-party production systems. All data is synthetic or sourced from public vulnerability catalogs (NVD / MITRE CVE).

### Authors
- **Ignacio Bobes Elso** — 2º DAM
- **Pablo Soriano Martínez** — 2º DAM

---

## Architecture

Both clients communicate exclusively with the common **Spring Boot HTTPS REST API**—never directly with database tables.

```text
Ionic Angular Web Client (DI)  ── HTTPS / JSON ──┐
                                                 ├──► Spring Boot REST API (PSP + AD + SGE)
Android Mobile App (PMDM)      ── HTTPS / JSON ──┘       ├── JPA / Hibernate + JDBC DAOs ──► Supabase (PostgreSQL)
                                                         ├── Spring Security RBAC + JWT ───► Supabase Auth
                                                         └── ExecutorService + ReentrantLock (Concurrency)
```

---

## Repository Structure

```text
IntermodularDAM2/
├── backend/              # Spring Boot 4.2 REST API over HTTPS/SSL (JPA, JDBC DAOs, RBAC, Concurrency)
├── IntermodularDAM/      # Ionic Angular web SPA + Capacitor Android project (android/)
├── database/             # Supabase SQL schema, idempotent seed script, ER diagram, DB setup guide
├── data/                 # Synthetic & public JSON datasets (providers, assets, 25 real CVEs, invalid test file)
├── docs/                 # Use cases & diagrams, Postman collection, mobile UI prototypes, transversal modules
├── .env.example          # Externalized configuration template (no real secrets)
└── README.md             # Project documentation (EN)
```

---

## Prerequisites

- **Java JDK 21 (LTS)** *(recommended: works for both Spring Boot and Android Gradle 8.14.3; the backend also compiles on JDK 25/27, but Android builds require JDK 17–24)*
- **Node.js 20+** and **npm**
- **Supabase project** (PostgreSQL + Supabase Auth) for live execution *(automated backend tests run offline with in-memory H2 without `.env`)*
- **Android Studio + Android SDK** *(only required to compile/run the Android APK)*

---

## Setup & Configuration (Quick Start After Cloning)

### 1. Clone the repository
```bash
git clone https://github.com/PabloSorMar/IntermodularDAM2.git
cd IntermodularDAM2
```

> **Quick offline check (no `.env` required):** You can verify the entire backend and frontend immediately after cloning by running the automated test suites (the backend uses in-memory H2 in PostgreSQL compatibility mode):
> ```powershell
> cd backend; .\mvnw.cmd test
> cd ..\IntermodularDAM; npm install; npm run test:unit
> ```

### 2. Create the local `.env` file
Copy `.env.example` to `.env` in the repository root (`.env` is gitignored and must **never** be committed):

```powershell
# Windows (PowerShell)
Copy-Item .env.example .env
```

```bash
# Linux / macOS
cp .env.example .env
```

Fill in your Supabase values inside `.env`:
- `SUPABASE_URL` / `NEXT_PUBLIC_SUPABASE_URL`
- `SUPABASE_PUBLISHABLE_KEY` / `NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY`
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`  
  *(Recommended: use Supabase **Connect → Direct → Session pooler** on port `5432` for full IPv4 & IPv6 compatibility, e.g., `aws-0-eu-central-1.pooler.supabase.com` and `postgres.<project_ref>`.)*

### 3. Initialize the database (Supabase)
Follow [database/README.md](database/README.md):
1. Run [database/001_supabase_schema.sql](database/001_supabase_schema.sql) in Supabase **SQL Editor** (creates the 8 tables, CVSS `CHECK` constraints, `auth.users` trigger, and RLS).
2. Create the 3 test accounts in **Authentication → Users** (with *Auto Confirm User* enabled) and assign their roles in `public.profiles`.
3. Run [database/002_seed_initial_data.sql](database/002_seed_initial_data.sql) to seed the 5 initial ICT providers and 8 assets.

---

## Running the Application

### Backend (Spring Boot over HTTPS on port `8443`)

**Windows (PowerShell or CMD):**
```powershell
powershell -ExecutionPolicy Bypass -File .\backend\run.ps1
```
*(Automatically generates a local self-signed SSL certificate at `backend/certs/localhost.p12` on first run and starts Spring Boot via Maven Wrapper. Using `powershell -ExecutionPolicy Bypass -File` prevents Windows from opening `.ps1` in Notepad or blocking unsigned scripts.)*

**Linux / macOS:**
```bash
mkdir -p backend/certs
keytool -genkeypair -alias vulnfollowup -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore backend/certs/localhost.p12 \
  -storepass changeit -validity 365 \
  -dname "CN=localhost, OU=VulnFollowUp, O=DAM2, L=Madrid, C=ES" \
  -ext "SAN=dns:localhost,ip:127.0.0.1"

cd backend
./mvnw spring-boot:run
```

Verify health check: `https://localhost:8443/api/health` (accept the local self-signed certificate warning in your browser).

### Web Client (Ionic Angular on port `4200`)
```bash
cd IntermodularDAM
npm install
npm start
```
Open `http://localhost:4200` (uses `proxy.conf.json` to forward `/api` to `https://127.0.0.1:8443`).

### Android App (Capacitor)
See the dedicated guide in [IntermodularDAM/ANDROID.md](IntermodularDAM/ANDROID.md).  
Ensure `JAVA_HOME` points to **JDK 21** before building the APK with `gradlew assembleDebug`.

---

## Test Users & Roles (RBAC)

| Email | Role | Permissions |
| :--- | :--- | :--- |
| `admin@vulnfollowup.local` | `ADMIN` | Full management: assets, vulnerabilities, imports, and ICT providers |
| `analyst@vulnfollowup.local` | `ANALYST` | Manage assets & vulnerabilities, remediation, CVSS assessments, JSON imports; read providers |
| `viewer@vulnfollowup.local` | `VIEWER` | Read-only access to assets, vulnerabilities, dashboard, and provider reports |

*(Passwords are configured locally in Supabase Auth and Postman environment—never stored in Git.)*

---

## Core API Endpoints

| Method & Path | Access | Description |
| :--- | :--- | :--- |
| `GET /api/health` | Public | Service health check |
| `POST /api/auth/login` | Public | Authenticate via Supabase Auth and return JWT + role |
| `GET /api/auth/me` | Authenticated | Return current authenticated user profile and role |
| `GET / POST / PUT /api/assets` | All / `ADMIN`, `ANALYST` | List, create, and edit assets (`PATCH /{id}/status`) |
| `GET / POST /api/vulnerabilities` | All / `ADMIN`, `ANALYST` | Filter/paginate vulnerabilities and create new records |
| `GET /api/vulnerabilities/{id}` | All | Full vulnerability detail, CVSS history, and remediation events |
| `PATCH /api/vulnerabilities/{id}/status` | `ADMIN`, `ANALYST` | Update status/owner/evidence with optimistic locking (`409` on conflict) |
| `POST /api/vulnerabilities/{id}/assessment` | `ADMIN`, `ANALYST` | Save a validated CVSS v3.1 / v4.0 assessment |
| `POST /api/vulnerabilities/import` | `ADMIN`, `ANALYST` | Transactional JDBC JSON import with full rollback (`?async=true` via `ExecutorService`) |
| `GET /api/dashboard/summary` | All | Aggregated metrics by severity and status (JDBC DAO) |
| `GET / POST / PUT /api/providers` | All / `ADMIN` | Manage ICT providers (DORA) |
| `GET /api/providers/{id}/report` | All | Pending vulnerabilities per provider with *"at risk"* business rule |

---

## Running Tests & Postman

### Automated Tests (work without `.env`)
```powershell
# Backend (17 integration, JPA, JDBC rollback, concurrency & RBAC tests using in-memory H2)
cd backend
.\mvnw.cmd test

# Frontend (ESLint, E2E typecheck, Vitest unit tests, production build)
cd IntermodularDAM
npm run eslint
npm run typecheck:e2e
npm run test:unit
npm run build
```

### Postman Collection
Import [docs/api/VulnFollowUp.postman_collection.json](docs/api/VulnFollowUp.postman_collection.json) and [docs/api/VulnFollowUp.postman_environment.json](docs/api/VulnFollowUp.postman_environment.json), replace the `REEMPLAZAR_*` password placeholders locally, and follow [docs/api/README.md](docs/api/README.md).

---

## Project Documentation
- **Use Cases & Flow Diagrams:** [docs/CASOS_DE_USO_Y_DIAGRAMAS.md](docs/CASOS_DE_USO_Y_DIAGRAMAS.md)
- **Entity-Relationship Diagram:** [database/ER_DIAGRAM.md](database/ER_DIAGRAM.md)
- **60% Milestone Checklist:** [docs/CHECKLIST_HITO_60.md](docs/CHECKLIST_HITO_60.md)
- **Full Project Checklist:** [docs/CHECKLIST_PROYECTO_COMPLETO.md](docs/CHECKLIST_PROYECTO_COMPLETO.md)
- **Mobile UI Prototype & Wireframes:** [docs/ui/README.md](docs/ui/README.md) · [Figma Wireframes](https://www.figma.com/design/qlrwnw0SdEnFA3JtQm6Bqx/VulnFollowUp---Wireframes-M%C3%B3vil?node-id=0-1&t=ARdLBDZDvTyEJ1ZQ-1)
- **Transversal Modules:** `docs/english/`, `docs/ipe/`, `docs/sge/`, `docs/digitalizacion/`, `docs/sostenibilidad/`
