# EPRS Prototype

Electronic Patient Record System prototype built with:

- React + Vite + Tailwind + Axios + Recharts
- Spring Boot REST API
- MongoDB
- JWT authentication with role-based access

## Project Structure

```text
untitled3/
├─ backend/
│  ├─ pom.xml
│  ├─ sample-data.json
│  └─ src/main/
│     ├─ java/com/eprs/api/
│     │  ├─ auth/
│     │  ├─ bootstrap/
│     │  ├─ common/
│     │  ├─ dashboard/
│     │  ├─ forms/
│     │  ├─ organizations/
│     │  ├─ patients/
│     │  ├─ qa/
│     │  ├─ security/
│     │  └─ users/
│     └─ resources/application.yml
├─ frontend/
│  ├─ package.json
│  └─ src/
│     ├─ api/
│     ├─ components/
│     ├─ context/
│     ├─ pages/
│     └─ routes/
└─ README.md
```

## Core Modules

- `auth`: JWT login/registration and organization lookup
- `patients`: ePCR patient records with organization scoping
- `forms`: dynamic form definitions and runtime submissions
- `qa`: QA/QI review workflow with comments and status changes
- `dashboard`: summary metrics and chart-friendly aggregates

## Roles

- `ADMIN`: full system access
- `PROVIDER_ORG`: organization-scoped records + QA capability
- `MEDICAL_PERSONNEL`: organization-scoped records, no QA authoring

## MongoDB Collections

- `users`
- `organizations`
- `patients`
- `forms`
- `form_submissions`
- `qa_reviews`

`forms` stores the dynamic form definitions. `form_submissions` stores rendered form submissions.

## API Endpoints

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/organizations`

### Patients

- `GET /api/patients`
- `POST /api/patients`
- `PUT /api/patients/{id}`
- `DELETE /api/patients/{id}`

### Forms

- `GET /api/forms`
- `POST /api/forms`
- `PUT /api/forms/{id}`
- `GET /api/forms/submissions`
- `POST /api/forms/{id}/submissions`

### QA

- `GET /api/qa`
- `POST /api/qa`
- `PUT /api/qa/{id}`

### Dashboard

- `GET /api/dashboard`

## Seed Users

Loaded automatically on first backend startup:

- `admin@eprs.local` / `Password123!`
- `provider@eprs.local` / `Password123!`
- `medic@eprs.local` / `Password123!`

## Local Run

### Backend

Requirements:

- Java 17
- Maven
- MongoDB on `mongodb://localhost:27017/eprs`

Run:

```powershell
cd backend
mvn spring-boot:run
```

Default backend URL:

```text
http://localhost:8080
```

### Frontend

Requirements:

- Node.js

Run:

```powershell
cd frontend
npm install
npm run dev
```

Default frontend URL:

```text
http://localhost:5173
```

## Environment

Backend defaults are in `backend/src/main/resources/application.yml`.

- `SERVER_PORT`
- `MONGODB_URI`
- `JWT_SECRET`
- `JWT_EXPIRATION_MINUTES`
- `CORS_ALLOWED_ORIGINS`

Frontend API base URL can be overridden with:

```text
VITE_API_URL=http://localhost:8080/api
```
