# API Endpoints - AI Interview Preparation System

Base URL (dev): `http://localhost:8080/api`

## Conventions

- All requests and responses use JSON.
- Protected endpoints need the header `Authorization: Bearer <jwt>`.
- Logout is handled on the frontend by deleting the token (JWT is stateless), so there is no logout endpoint.
- Lists that can grow large take `?page=0&size=10`.
- Error response shape:
  `{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "Email already registered" }`
- Status codes: 200 OK, 201 Created, 204 No Content, 400 validation error, 401 not logged in, 403 wrong role, 404 not found, 409 conflict, 429 AI rate limit, 502 AI service failed.

Access levels: **Public** = anyone, **User** = any logged-in user, **Admin** = ADMIN role only.

## 1. Authentication and profile

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | /auth/register | Public | Create a student account |
| POST | /auth/login | Public | Returns JWT and user info |
| GET | /users/me | User | Get my profile |
| PUT | /users/me | User | Update my name |
| PUT | /users/me/password | User | Change my password |

## 2. Categories and difficulty

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | /categories | User | All categories with their subcategories |
| GET | /categories/{id} | User | One category with subcategories and question counts per difficulty |
| GET | /difficulty-levels | User | Beginner, Intermediate, Advanced |

## 3. Practice questions (served from the BST)

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | /practice/questions?subcategoryId=&difficultyId= | User | Questions for a topic (BST search) |
| GET | /practice/questions/random?subcategoryId=&difficultyId= | User | One random unattempted question |
| POST | /practice/questions/{id}/answer | User | Submit an answer, get result and explanation |
| GET | /practice/attempts?subcategoryId= | User | Which questions I already attempted |

## 4. AI mock interview (uses Queue and Stack)

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | /interviews | User | Start a session (subcategoryId, difficultyId, totalQuestions); fills the queue, returns question 1 |
| GET | /interviews/{id} | User | Current state: current question, progress, can go back or forward |
| POST | /interviews/{id}/answer | User | Submit answer; returns evaluation and the next question (queue dequeue) |
| GET | /interviews/{id}/previous | User | Go back to an answered question, read-only (stack pop) |
| GET | /interviews/{id}/forward | User | Return forward after going back (stack pop) |
| POST | /interviews/{id}/answers/{answerId}/retry-evaluation | User | Retry if the AI evaluation failed earlier |
| POST | /interviews/{id}/abandon | User | End the session early |
| GET | /interviews/{id}/report | User | Final report (generated when the queue is empty) |
| GET | /interviews?page=&size= | User | My interview history |

Example response of `POST /interviews/{id}/answer`:

```json
{
  "evaluation": {
    "score": 7,
    "positives": ["Correct definition of encapsulation"],
    "mistakes": ["Confused it with abstraction"],
    "missingConcepts": ["Access modifiers"],
    "correctExplanation": "...",
    "improvedAnswer": "...",
    "suggestions": ["Add a real-world example"]
  },
  "nextQuestion": { "order": 3, "text": "...", "difficulty": "Intermediate" },
  "finished": false
}
```

## 5. Coding practice

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | /coding/problems?difficultyId= | User | List problems |
| GET | /coding/problems/{id} | User | Description, examples, starter code |
| POST | /coding/problems/{id}/submissions | User | Submit code; stored and sent to AI for review (code is never executed) |
| GET | /coding/problems/{id}/submissions | User | My previous submissions and feedback |

## 6. Dashboard and analytics

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | /dashboard | User | Totals, average score, recent interviews, weak topics, recommended topics |
| GET | /analytics/topics | User | Score per topic (strong and weak areas) |
| GET | /analytics/trend | User | Score over time |
| GET | /analytics/recommendations | User | AI-generated recommendations (cached, not regenerated every call) |

## 7. Admin

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | /admin/stats | Admin | Users, questions, interviews, average score |
| GET | /admin/users?page=&size= | Admin | List students |
| PUT | /admin/users/{id}/role | Admin | Change role |
| DELETE | /admin/users/{id} | Admin | Delete a student |
| POST, PUT, DELETE | /admin/categories, /admin/categories/{id} | Admin | Manage categories |
| POST, PUT, DELETE | /admin/subcategories, /admin/subcategories/{id} | Admin | Manage subcategories |
| PUT | /admin/difficulty-levels/{id} | Admin | Rename a level only (the adaptive logic depends on exactly 3 levels) |
| GET, POST, PUT, DELETE | /admin/questions, /admin/questions/{id} | Admin | Manage questions (updates MySQL and the BST) |
| POST, PUT, DELETE | /admin/coding-problems, /admin/coding-problems/{id} | Admin | Manage coding problems |

## 8. DSA Lab (for the viva)

The demo endpoints use separate demo instances, so they never touch the live question tree. Every demo response returns the full structure so the page can redraw it.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| GET | /dsa/live/bst | User | Read-only view of the real BST used by the app |
| POST | /dsa/demo/bst/insert | User | Insert a key |
| GET | /dsa/demo/bst/search?key= | User | Search a key |
| DELETE | /dsa/demo/bst/{key} | User | Delete a key |
| GET | /dsa/demo/bst/inorder | User | Inorder traversal |
| POST | /dsa/demo/queue/enqueue | User | Enqueue |
| POST | /dsa/demo/queue/dequeue | User | Dequeue |
| GET | /dsa/demo/queue/peek | User | Peek |
| POST | /dsa/demo/stack/push | User | Push |
| POST | /dsa/demo/stack/pop | User | Pop |
| GET | /dsa/demo/stack/peek | User | Peek |
| POST | /dsa/demo/reset | User | Clear all demo structures |