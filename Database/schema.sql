-- =====================================================
-- AI Interview Preparation System - MySQL 8 schema
-- =====================================================
CREATE DATABASE IF NOT EXISTS ai_interview_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ai_interview_db;

-- ---------- Lookup tables ----------
CREATE TABLE roles (
  id   TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(20) NOT NULL UNIQUE            -- STUDENT, ADMIN
) ENGINE=InnoDB;

CREATE TABLE difficulty_levels (
  id          TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(20) NOT NULL UNIQUE,    -- Beginner, Intermediate, Advanced
  level_order TINYINT UNSIGNED NOT NULL UNIQUE -- 1, 2, 3 (used for adaptive difficulty)
) ENGINE=InnoDB;

-- ---------- Users ----------
CREATE TABLE users (
  id            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  full_name     VARCHAR(100) NOT NULL,
  email         VARCHAR(150) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,         -- BCrypt hash, never plain text
  role_id       TINYINT UNSIGNED NOT NULL,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB;

-- ---------- Content: categories, subcategories, questions ----------
CREATE TABLE categories (
  id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE subcategories (
  id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  category_id INT UNSIGNED NOT NULL,
  name        VARCHAR(100) NOT NULL,
  description VARCHAR(255),
  UNIQUE KEY uq_subcategory (category_id, name),
  CONSTRAINT fk_sub_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE questions (
  id             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  subcategory_id INT UNSIGNED NOT NULL,
  difficulty_id  TINYINT UNSIGNED NOT NULL,
  type           ENUM('MCQ','DESCRIPTIVE') NOT NULL,
  question_text  TEXT NOT NULL,
  model_answer   TEXT,                          -- reference answer for descriptive questions
  explanation    TEXT,
  source         ENUM('ADMIN','AI') NOT NULL DEFAULT 'ADMIN',
  created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_questions_topic_level (subcategory_id, difficulty_id),
  CONSTRAINT fk_q_subcategory FOREIGN KEY (subcategory_id) REFERENCES subcategories(id),
  CONSTRAINT fk_q_difficulty  FOREIGN KEY (difficulty_id)  REFERENCES difficulty_levels(id)
) ENGINE=InnoDB;

CREATE TABLE question_options (
  id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  question_id BIGINT UNSIGNED NOT NULL,
  option_text VARCHAR(500) NOT NULL,
  is_correct  BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_opt_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Practice mode ----------
CREATE TABLE practice_attempts (
  id                 BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id            BIGINT UNSIGNED NOT NULL,
  question_id        BIGINT UNSIGNED NOT NULL,
  selected_option_id BIGINT UNSIGNED NULL,      -- MCQ only
  answer_text        TEXT NULL,                 -- descriptive only
  is_correct         BOOLEAN NULL,
  attempted_at       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_attempt_user_question (user_id, question_id),
  CONSTRAINT fk_att_user     FOREIGN KEY (user_id)            REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_att_question FOREIGN KEY (question_id)        REFERENCES questions(id) ON DELETE CASCADE,
  CONSTRAINT fk_att_option   FOREIGN KEY (selected_option_id) REFERENCES question_options(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------- AI mock interviews ----------
CREATE TABLE interview_sessions (
  id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id             BIGINT UNSIGNED NOT NULL,
  subcategory_id      INT UNSIGNED NOT NULL,
  start_difficulty_id TINYINT UNSIGNED NOT NULL,
  total_questions     TINYINT UNSIGNED NOT NULL,
  status              ENUM('IN_PROGRESS','COMPLETED','ABANDONED') NOT NULL DEFAULT 'IN_PROGRESS',
  avg_score           DECIMAL(4,2) NULL,
  final_report        TEXT NULL,
  started_at          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  finished_at         TIMESTAMP NULL,
  INDEX idx_session_user_date (user_id, started_at),
  CONSTRAINT fk_sess_user        FOREIGN KEY (user_id)             REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_sess_subcategory FOREIGN KEY (subcategory_id)      REFERENCES subcategories(id),
  CONSTRAINT fk_sess_difficulty  FOREIGN KEY (start_difficulty_id) REFERENCES difficulty_levels(id)
) ENGINE=InnoDB;

CREATE TABLE interview_answers (
  id             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  session_id     BIGINT UNSIGNED NOT NULL,
  question_id    BIGINT UNSIGNED NULL,          -- NULL for AI-generated questions
  question_text  TEXT NOT NULL,                 -- snapshot, survives question deletion
  question_order TINYINT UNSIGNED NOT NULL,
  difficulty_id  TINYINT UNSIGNED NOT NULL,
  answer_text    TEXT NULL,                     -- NULL until the student answers
  answered_at    TIMESTAMP NULL,
  UNIQUE KEY uq_session_order (session_id, question_order),
  CONSTRAINT fk_ans_session    FOREIGN KEY (session_id)    REFERENCES interview_sessions(id) ON DELETE CASCADE,
  CONSTRAINT fk_ans_question   FOREIGN KEY (question_id)   REFERENCES questions(id) ON DELETE SET NULL,
  CONSTRAINT fk_ans_difficulty FOREIGN KEY (difficulty_id) REFERENCES difficulty_levels(id)
) ENGINE=InnoDB;

CREATE TABLE evaluation_results (
  id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  answer_id           BIGINT UNSIGNED NOT NULL UNIQUE,   -- one evaluation per answer
  score               TINYINT UNSIGNED NOT NULL,
  positives           JSON,
  mistakes            JSON,
  missing_concepts    JSON,
  suggestions         JSON,
  correct_explanation TEXT,
  improved_answer     TEXT,
  evaluated_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_score_range CHECK (score BETWEEN 0 AND 10),
  CONSTRAINT fk_eval_answer FOREIGN KEY (answer_id) REFERENCES interview_answers(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Progress summary (updated after every evaluated answer) ----------
CREATE TABLE user_progress (
  id                BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id           BIGINT UNSIGNED NOT NULL,
  subcategory_id    INT UNSIGNED NOT NULL,
  attempted_count   INT UNSIGNED NOT NULL DEFAULT 0,
  avg_score         DECIMAL(4,2) NOT NULL DEFAULT 0,
  last_practiced_at TIMESTAMP NULL,
  UNIQUE KEY uq_user_subcategory (user_id, subcategory_id),
  CONSTRAINT fk_prog_user        FOREIGN KEY (user_id)        REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_prog_subcategory FOREIGN KEY (subcategory_id) REFERENCES subcategories(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Coding practice ----------
CREATE TABLE coding_problems (
  id             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  title          VARCHAR(150) NOT NULL,
  description    TEXT NOT NULL,
  difficulty_id  TINYINT UNSIGNED NOT NULL,
  subcategory_id INT UNSIGNED NULL,
  examples       JSON,                           -- [{"input": "...", "output": "..."}]
  constraints    TEXT,
  starter_code   TEXT,
  CONSTRAINT fk_cp_difficulty  FOREIGN KEY (difficulty_id)  REFERENCES difficulty_levels(id),
  CONSTRAINT fk_cp_subcategory FOREIGN KEY (subcategory_id) REFERENCES subcategories(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE coding_submissions (
  id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id      BIGINT UNSIGNED NOT NULL,
  problem_id   BIGINT UNSIGNED NOT NULL,
  language     VARCHAR(30) NOT NULL,
  code         MEDIUMTEXT NOT NULL,
  ai_feedback  TEXT NULL,
  score        TINYINT UNSIGNED NULL,
  submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_sub_user_problem (user_id, problem_id),
  CONSTRAINT chk_sub_score CHECK (score IS NULL OR score BETWEEN 0 AND 10),
  CONSTRAINT fk_sub_user    FOREIGN KEY (user_id)    REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_sub_problem FOREIGN KEY (problem_id) REFERENCES coding_problems(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------- Seed data (lookup tables only) ----------
INSERT INTO roles (name) VALUES ('STUDENT'), ('ADMIN');

INSERT INTO difficulty_levels (name, level_order) VALUES
  ('Beginner', 1), ('Intermediate', 2), ('Advanced', 3);