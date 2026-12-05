# FinPulse — Personal Expense Tracker (Indian Banking & UPI)

Full-stack Personal Expense Tracker built with **Java 21 + Spring Boot 3** and **React 18 + TypeScript + Tailwind CSS**, featuring Indian bank/UPI SMS parsing, UTR-based deduplication, simulated RBI Account Aggregator (Setu/Finvu) consent & sync, auto-categorization, category budget alerts (80% / 100%), and interactive Recharts analytics.

## Monorepo Layout

- `backend/` — Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, PostgreSQL, Flyway, Maven
- `frontend/` — React 18, Vite, TypeScript, Tailwind CSS, Recharts, TanStack Query, Axios, Lucide Icons
- `docker-compose.yml` — Local PostgreSQL 16 database for development

## Quick Start

### 1. Start PostgreSQL
```bash
docker compose up -d
```

### 2. Run Backend (Spring Boot)
```bash
cd backend
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`. Flyway automatically executes `V1__init_schema.sql`.

### 3. Run Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`.
# Expense-Tracker
