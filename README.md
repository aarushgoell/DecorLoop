# DecorLoop

DecorLoop is a DIY home celebration decoration rental marketplace.

This repository is structured as a monorepo containing two independent applications:

- `frontend/` — React + Vite (JavaScript)
- `backend/` — Spring Boot + Maven (Java 21)

## Project Structure

```text
decorloop/
├── frontend/   # React + Vite client application
├── backend/    # Spring Boot REST API server
├── .gitignore
└── README.md
```

## Prerequisites

- **Node.js** (v18+ recommended) and **npm** (for the frontend)
- **Java JDK 21** (for the backend; the included Maven Wrapper `./mvnw` downloads Maven automatically if `mvn` is not installed globally)

## Getting Started

### 1. Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

The Vite development server starts on `http://localhost:5173` by default.

Optional: copy `frontend/.env.example` to `frontend/.env` when configuring future environment variables:

```bash
cp frontend/.env.example frontend/.env
```

### 2. Run the Backend

```bash
cd backend
./mvnw spring-boot:run
```

> On Windows, use `mvnw.cmd spring-boot:run`. If you have Maven installed globally, `mvn spring-boot:run` also works.

The Spring Boot application starts on `http://localhost:8080` by default.

### 3. Run Backend Tests

```bash
cd backend
./mvnw test
```

