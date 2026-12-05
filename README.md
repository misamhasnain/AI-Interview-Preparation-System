# AI Interview Preparation System

A web application where students practice technical interview questions (MCQ and descriptive), get instant server-side grading, and receive AI feedback on descriptive answers. Built as a 3rd semester Data Structures and Algorithms project at DUET.

## Features

- Register and login with JWT authentication (roles: STUDENT, ADMIN)
- Browse categories and subcategories (Data Structures, Algorithms, Java)
- Practice MCQ and descriptive questions
- MCQ answers are graded on the server, correct answers are never sent to the browser before submit
- AI feedback on descriptive answers using Google Gemini
- Attempt history with MCQ accuracy
- Admin panel: create subcategories, add, edit and delete questions

## Tech stack

- Backend: Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL
- Frontend: React, Vite, Tailwind CSS, React Router, Axios
- AI: Google Gemini API

## Project structure

```
backend/    Spring Boot REST API
frontend/   React application
```

## Setup

### Prerequisites

- JDK 21
- Node.js 18+
- MySQL 8

### 1. Database

Create the database and run the schema:

```sql
CREATE DATABASE ai_interview_db;
```

Then run the project's `schema.sql` against `ai_interview_db`. Hibernate only validates the schema, it never changes it.

### 2. Backend

Set environment variables (PowerShell) and start the server:

```powershell
cd backend
$env:JWT_SECRET = "a-random-string-of-at-least-32-characters"
$env:DB_PASSWORD = "your-mysql-password"
$env:ADMIN_PASSWORD = "password-for-the-admin-account"
$env:GEMINI_API_KEY = "your-gemini-key"      # optional, only for AI feedback
$env:GEMINI_MODEL = "gemini-flash-latest"    # optional
.\mvnw.cmd spring-boot:run
```

The API runs on http://localhost:8080.

| Variable | Required | Description |
|---|---|---|
| `DB_URL` | no | JDBC URL, default `jdbc:mysql://localhost:3306/ai_interview_db` |
| `DB_USERNAME` | no | Default `root` |
| `DB_PASSWORD` | yes | MySQL password |
| `JWT_SECRET` | yes | Secret used to sign tokens |
| `ADMIN_PASSWORD` | yes | Password of `admin@aiinterview.local` |
| `GEMINI_API_KEY` | no | Without it, AI feedback returns 503 |
| `GEMINI_MODEL` | no | Default `gemini-flash-latest` |

Never commit real passwords or keys. Use environment variables only.

### 3. Frontend

```powershell
cd frontend
npm install
npm run dev
```

The app runs on http://localhost:5173. To point it to another backend, set `VITE_API_URL`.

## API overview

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Create a student account |
| POST | `/api/auth/login` | public | Login, returns token and user |
| GET | `/api/categories` | user | List categories |
| GET | `/api/categories/{id}/subcategories` | user | List subcategories |
| POST | `/api/categories/{id}/subcategories` | admin | Create subcategory |
| GET | `/api/difficulties` | user | List difficulty levels |
| GET | `/api/practice/questions?subcategoryId=` | user | Questions without answers |
| POST | `/api/practice/submit` | user | Submit answers, get grading |
| GET | `/api/practice/history` | user | Own attempt history |
| POST | `/api/ai/feedback` | user | AI feedback for a descriptive answer |
| GET/POST/PUT/DELETE | `/api/questions` | admin (write) | Question management |

## Screenshots

Add screenshots here (login, dashboard, practice, history, admin panel).

## Author

Misam Hasnain, DUET.
## Data Structures and OOP

All three data structures are implemented manually in Java (package `com.aiinterview.backend.dsa`). No `java.util.Stack`, `Queue`, `Deque`, `LinkedList` or `TreeMap` is used.

| Structure | Class | Used in the app |
|---|---|---|
| Binary Search Tree | `BinarySearchTree`, `QuestionIndex` | Search page: A-Z list (in-order traversal), "starts with" (range search), keyword search |
| Queue (FIFO) | `LinkedQueue` | Mock Interview: questions are asked in first-in, first-out order |
| Stack (LIFO) | `LinkedStack` | Mock Interview: Back button (visited stack) and forward stack |

Endpoints: `GET /api/search/questions?mode=all|prefix|keyword&q=` and `POST /api/mock/start`, `/api/mock/{id}/next`, `/api/mock/{id}/previous`.

### OOP concepts

- **Encapsulation:** `InterviewQuestion` has private final fields, validated in its constructor.
- **Inheritance:** `LinkedStack` and `LinkedQueue` extend `AbstractLinkedStructure`; `McqQuestion` and `DescriptiveQuestion` extend `InterviewQuestion`.
- **Abstraction:** `AbstractLinkedStructure` and `InterviewQuestion` are abstract classes with abstract methods.
- **Interfaces:** `Container`, `LinearStructure`, `Searchable`.
- **Polymorphism:** `McqQuestion` overrides `matches()` to also search its options; one `drain(LinearStructure)` method works for both stack and queue.
- **Classes and objects:** `QuestionIndex`, `MockInterviewSession`, and the service classes.

### Tests

`DsaSelfTest` covers push, pop, peek, enqueue, dequeue, BST insert, search, delete, traversals, range search and the empty-structure exceptions (64 checks, 0 failed).

Run: `java -cp "target/test-classes;target/classes" com.aiinterview.backend.dsa.DsaSelfTest`

### Limitations

- The BST is not self-balancing, so its height depends on insertion order.
- Mock interview sessions are kept in memory and are lost on server restart.
