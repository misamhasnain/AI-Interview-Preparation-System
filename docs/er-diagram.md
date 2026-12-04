# ER Diagram - AI Interview Preparation System

```mermaid
erDiagram
    roles ||--o{ users : "has"
    categories ||--o{ subcategories : "contains"
    subcategories ||--o{ questions : "groups"
    difficulty_levels ||--o{ questions : "rates"
    questions ||--o{ question_options : "has options"

    users ||--o{ practice_attempts : "makes"
    questions ||--o{ practice_attempts : "attempted in"
    question_options |o--o{ practice_attempts : "selected in"

    users ||--o{ interview_sessions : "takes"
    subcategories ||--o{ interview_sessions : "topic of"
    difficulty_levels ||--o{ interview_sessions : "starts at"
    interview_sessions ||--o{ interview_answers : "contains"
    questions |o--o{ interview_answers : "source of"
    difficulty_levels ||--o{ interview_answers : "level of"
    interview_answers ||--o| evaluation_results : "evaluated by"

    users ||--o{ user_progress : "tracked in"
    subcategories ||--o{ user_progress : "tracked for"

    difficulty_levels ||--o{ coding_problems : "rates"
    subcategories |o--o{ coding_problems : "tagged with"
    users ||--o{ coding_submissions : "submits"
    coding_problems ||--o{ coding_submissions : "receives"

    roles {
        tinyint id PK
        varchar name
    }
    users {
        bigint id PK
        varchar full_name
        varchar email
        varchar password_hash
        tinyint role_id FK
    }
    difficulty_levels {
        tinyint id PK
        varchar name
        tinyint level_order
    }
    categories {
        int id PK
        varchar name
    }
    subcategories {
        int id PK
        int category_id FK
        varchar name
    }
    questions {
        bigint id PK
        int subcategory_id FK
        tinyint difficulty_id FK
        enum type
        text question_text
        enum source
    }
    question_options {
        bigint id PK
        bigint question_id FK
        varchar option_text
        boolean is_correct
    }
    practice_attempts {
        bigint id PK
        bigint user_id FK
        bigint question_id FK
        bigint selected_option_id FK
        boolean is_correct
    }
    interview_sessions {
        bigint id PK
        bigint user_id FK
        int subcategory_id FK
        tinyint start_difficulty_id FK
        enum status
        decimal avg_score
    }
    interview_answers {
        bigint id PK
        bigint session_id FK
        bigint question_id FK
        text question_text
        tinyint question_order
        tinyint difficulty_id FK
        text answer_text
    }
    evaluation_results {
        bigint id PK
        bigint answer_id FK
        tinyint score
        json positives
        json mistakes
        json missing_concepts
    }
    user_progress {
        bigint id PK
        bigint user_id FK
        int subcategory_id FK
        int attempted_count
        decimal avg_score
    }
    coding_problems {
        bigint id PK
        varchar title
        tinyint difficulty_id FK
        int subcategory_id FK
        json examples
    }
    coding_submissions {
        bigint id PK
        bigint user_id FK
        bigint problem_id FK
        varchar language
        tinyint score
    }
```

## Notes for the viva

- **One-to-one:** `interview_answers` to `evaluation_results`. The `UNIQUE` constraint on `answer_id` enforces it.
- **Many-to-many (resolved):** users and subcategories are linked through `user_progress`, which has a unique pair per user and topic.
- **Optional (`|o`) links:** `question_id` in `interview_answers` and `selected_option_id` in `practice_attempts` can be `NULL`, so AI-generated questions and descriptive answers fit the same tables.