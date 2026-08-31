# LoanVerify AI — Intain FinTech Challenge 2026

A full-stack prototype for the Intain Full Stack Track: ingest messy loan records,
normalize them, validate data quality, review exceptions with AI assistance,
create verified records, and maintain an auditable history with SHA-256 hashes.

## Stack
- Backend: Java 17, Spring Boot 3.5, Maven
- Frontend: React 18 + Vite
- Database: H2 by default (zero setup); MySQL profile included
- File ingestion: CSV
- AI assistance: optional OpenAI-compatible API; deterministic fallback when no API key exists
- Hashing: SHA-256
- REST APIs
- No authentication dependency required for the demo; reviewer role is simulated in the UI

## Project structure
backend/  -> Spring Boot REST API
frontend/ -> React/Vite UI
sample-data/ -> sample messy CSV
docs/ -> architecture and demo notes

## Requirements
- Java 17+
- Maven 3.9+ (or IntelliJ IDEA's Maven support)
- Node.js 18+ and npm 9+

## Easiest IntelliJ run
1. Extract the ZIP.
2. Open the `backend` folder as a Maven project in IntelliJ.
3. Set Project SDK to Java 17 or newer.
4. Run `com.intain.loanverify.LoanVerifyApplication`.
5. In a terminal, open `frontend`.
6. Run:
   npm install
   npm run dev
7. Open the URL printed by Vite, normally http://localhost:5173

The frontend expects the backend at http://localhost:8080.

## Backend API
- GET  /api/health
- POST /api/loans/import   multipart file=CSV
- GET  /api/loans
- GET  /api/loans/{id}
- POST /api/loans/{id}/resolve
- POST /api/loans/{id}/ai-explanation
- GET  /api/audit-logs
- GET  /api/dashboard

## Sample CSV
Use:
sample-data/messy-loans.csv

The sample deliberately contains missing values, duplicate loan IDs, negative amounts,
invalid interest rates, and an invalid term so the dashboard immediately demonstrates
the exception workflow.

## MySQL (optional)
The default application uses H2 so reviewers can run it immediately.
To use MySQL, create a database named `loanverify`, then run with:
mvn spring-boot:run -Dspring-boot.run.profiles=mysql

Update `backend/src/main/resources/application-mysql.properties` if needed.

## Optional AI
The app works without an API key. If `OPENAI_API_KEY` is supplied, the backend attempts
an OpenAI-compatible chat completion for exception explanations. If the call fails or
the key is absent, a safe deterministic explanation is returned so the demo remains
fully runnable offline.

Environment variables:
OPENAI_API_KEY=...
OPENAI_BASE_URL=https://api.openai.com/v1
OPENAI_MODEL=gpt-4o-mini

## Demo flow
1. Start backend and frontend.
2. Upload `sample-data/messy-loans.csv`.
3. Open the exception table.
4. Select an invalid loan.
5. Click "AI Explain".
6. Correct a field and resolve the exception.
7. Show the audit log.
8. Show the SHA-256 record hash on the loan detail.

## Important
This is a competition prototype. Before production deployment, add real authentication/authorization,
stronger schema validation, antivirus scanning for uploads, rate limiting, encrypted secrets,
structured observability, migrations, tests, and production deployment configuration.
