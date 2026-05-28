-- ============================================================
-- COMPASS — Schéma PostgreSQL V1
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- ============================================================
-- ENUM TYPES
-- ============================================================

CREATE TYPE review_type AS ENUM ('school', 'internship');
CREATE TYPE review_status AS ENUM ('pending', 'published', 'rejected');

CREATE TYPE internship_type AS ENUM ('stage', 'alternance');
CREATE TYPE salary_range AS ENUM (
    'none',
    'between_less_than_500',
    'between_500_and_800',
    'between_800_and_1200',
    'between_1200_and_1500',
    'more_than_1500'
);

CREATE TYPE forum_thread_status AS ENUM ('visible', 'hidden');
CREATE TYPE forum_message_status AS ENUM ('pending', 'visible', 'hidden');

-- ============================================================
-- SCHOOLS
-- ============================================================

CREATE TABLE schools (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(255) NOT NULL,
    city            VARCHAR(100) NOT NULL,
    domains         TEXT[]       NOT NULL DEFAULT '{}',
    description     TEXT,
    key_points TEXT[] NOT NULL DEFAULT '{}',
    rating_avg      FLOAT        NOT NULL DEFAULT 0 CHECK (rating_avg BETWEEN 0 AND 5),
    review_count    INT          NOT NULL DEFAULT 0,
    rating_courses_avg FLOAT DEFAULT 0,
    rating_job_market_avg FLOAT DEFAULT 0,
    rating_teaching_avg FLOAT DEFAULT 0,
    rating_workload_avg FLOAT DEFAULT 0,
    rating_faculty_avg FLOAT DEFAULT 0,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- COMPANIES
-- ============================================================

CREATE TABLE companies (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(255) NOT NULL,
    city            VARCHAR(100) NOT NULL,
    sector          VARCHAR(100),
    siren           VARCHAR(14)  UNIQUE,
    description     TEXT,
    key_points TEXT[] NOT NULL DEFAULT '{}',
    rating_avg      FLOAT        NOT NULL DEFAULT 0 CHECK (rating_avg BETWEEN 0 AND 5),
    review_count    INT          NOT NULL DEFAULT 0,
    rating_atmosphere_avg FLOAT DEFAULT 0,
    rating_supervision_avg FLOAT DEFAULT 0,
    rating_tasks_avg FLOAT DEFAULT 0,
    validated       BOOLEAN      NOT NULL DEFAULT FALSE,
    proposed_by     VARCHAR(128),
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ============================================================
-- USER <-> SCHOOLS (écoles fréquentées)
-- ============================================================

CREATE TABLE user_schools (
    user_id         VARCHAR(128) NOT NULL,
    school_id       UUID NOT NULL REFERENCES schools(id) ON DELETE CASCADE,
    date_start      DATE,
    date_end        DATE,
    PRIMARY KEY (user_id, school_id)
);

-- ============================================================
-- USER <-> COMPANIES (stages réalisés)
-- ============================================================

CREATE TABLE user_companies (
    user_id         VARCHAR(128) NOT NULL,
    company_id      UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    date_start      DATE,
    date_end        DATE,
    PRIMARY KEY (user_id, company_id)
);

-- ============================================================
-- REVIEWS (table de base commune)
-- ============================================================

CREATE TABLE reviews (
   id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
   user_id             VARCHAR(128),
   type                review_type   NOT NULL,
   date_start          DATE          NOT NULL,
   date_end            DATE          NOT NULL,
   rating_global       FLOAT         NOT NULL CHECK (rating_global BETWEEN 0 AND 5),
   content             TEXT          NOT NULL CHECK (char_length(content) BETWEEN 100 AND 2000),
   anonymous           BOOLEAN       NOT NULL DEFAULT FALSE,
   status              review_status NOT NULL DEFAULT 'pending',
   rejection_reason    TEXT,
   ai_confidence       FLOAT         CHECK (ai_confidence BETWEEN 0 AND 100),
   created_at          TIMESTAMP     NOT NULL DEFAULT NOW(),
   updated_at          TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- ============================================================
-- SCHOOL REVIEWS
-- ============================================================

CREATE TABLE school_reviews (
   id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
   review_id           UUID NOT NULL UNIQUE REFERENCES reviews(id) ON DELETE CASCADE,
   school_id           UUID NOT NULL REFERENCES schools(id) ON DELETE CASCADE,
   program             VARCHAR(255),
   rating_courses      FLOAT  NOT NULL CHECK (rating_courses BETWEEN 1 AND 5),
   rating_job_market   FLOAT  CHECK (rating_job_market BETWEEN 1 AND 5),
   rating_teaching     FLOAT  CHECK (rating_teaching BETWEEN 1 AND 5),
   rating_workload     FLOAT  CHECK (rating_workload BETWEEN 1 AND 5),
   rating_faculty      FLOAT  CHECK (rating_faculty BETWEEN 1 AND 5)
);

CREATE UNIQUE INDEX idx_school_review_unique
    ON school_reviews (school_id, review_id);

-- ============================================================
-- INTERNSHIP REVIEWS
-- ============================================================

CREATE TABLE internship_reviews (
   id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
   review_id               UUID             NOT NULL UNIQUE REFERENCES reviews(id) ON DELETE CASCADE,
   company_id              UUID             NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
   school_id               UUID             REFERENCES schools(id) ON DELETE SET NULL,
   position                VARCHAR(255)     NOT NULL,
   type                    internship_type  NOT NULL,
   duration_weeks          INT              NOT NULL,
   search_duration_weeks   INT,
   rating_atmosphere       FLOAT            NOT NULL CHECK (rating_atmosphere BETWEEN 1 AND 5),
   rating_supervision      FLOAT            CHECK (rating_supervision BETWEEN 1 AND 5),
   rating_tasks            FLOAT            CHECK (rating_tasks BETWEEN 1 AND 5),
   salary_range            salary_range
);

-- ============================================================
-- FORUM THREADS
-- ============================================================

CREATE TABLE forum_threads (
   id          UUID                NOT NULL PRIMARY KEY DEFAULT uuid_generate_v4(),
   user_id     VARCHAR(128),
   school_id   UUID                REFERENCES schools(id) ON DELETE CASCADE,
   company_id  UUID                REFERENCES companies(id) ON DELETE CASCADE,
   title       VARCHAR(255)        NOT NULL,
   status      forum_thread_status NOT NULL DEFAULT 'visible',
   created_at  TIMESTAMP           NOT NULL DEFAULT NOW(),
   updated_at  TIMESTAMP           NOT NULL DEFAULT NOW(),
   CONSTRAINT chk_thread_entity CHECK (
      (school_id IS NOT NULL AND company_id IS NULL) OR
      (school_id IS NULL AND company_id IS NOT NULL)
   )
);

-- ============================================================
-- FORUM MESSAGES
-- ============================================================

CREATE TABLE forum_messages (
   id              UUID                 PRIMARY KEY DEFAULT uuid_generate_v4(),
   thread_id       UUID                 NOT NULL REFERENCES forum_threads(id) ON DELETE CASCADE,
   user_id         VARCHAR(128),
   content         TEXT                 NOT NULL,
   is_first        BOOLEAN              NOT NULL DEFAULT FALSE,
   report_count    INT                  NOT NULL DEFAULT 0,
   ai_confidence   FLOAT                CHECK (ai_confidence BETWEEN 0 AND 100),
   status          forum_message_status NOT NULL DEFAULT 'pending',
   created_at      TIMESTAMP            NOT NULL DEFAULT NOW(),
   anonymous       BOOLEAN              NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX idx_forum_first_message
    ON forum_messages (thread_id) WHERE is_first = TRUE;

-- ============================================================
-- LIKES
-- ============================================================

CREATE TABLE likes (
   id          UUID      PRIMARY KEY DEFAULT uuid_generate_v4(),
   user_id     VARCHAR(128) NOT NULL,
   school_id   UUID      REFERENCES schools(id) ON DELETE CASCADE,
   company_id  UUID      REFERENCES companies(id) ON DELETE CASCADE,
   created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
   CONSTRAINT chk_like_entity CHECK (
       (school_id IS NOT NULL AND company_id IS NULL) OR
       (school_id IS NULL AND company_id IS NOT NULL)
       ),
   UNIQUE (user_id, school_id),
   UNIQUE (user_id, company_id)
);

-- ============================================================
-- REPORTS
-- ============================================================

CREATE TABLE reports (
   id          UUID      PRIMARY KEY DEFAULT uuid_generate_v4(),
   reporter_id VARCHAR(128) NOT NULL,
   review_id   UUID      REFERENCES reviews(id) ON DELETE CASCADE,
   message_id  UUID      REFERENCES forum_messages(id) ON DELETE CASCADE,
   reason      TEXT      NOT NULL,
   created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
   CONSTRAINT chk_report_target CHECK (
       (review_id IS NOT NULL AND message_id IS NULL) OR
       (review_id IS NULL AND message_id IS NOT NULL)
      )
);

-- ============================================================
-- GLOBAL SEARCH VIEW CREATION
-- ============================================================
-- This view unifies schools and companies into a single dataset
-- to enable seamless global pagination and filtering.
DROP TABLE IF EXISTS public.global_search_view CASCADE;
DROP VIEW IF EXISTS public.global_search_view CASCADE;

CREATE OR REPLACE VIEW global_search_view AS
SELECT
    id,
    name,
    city,
    description,
    domains as tags,
    rating_avg,
    review_count,
    'SCHOOL' as type,
    -- School-specific ratings (company-specific columns will be NULL)
    rating_courses_avg,
    rating_job_market_avg,
    rating_teaching_avg,
    rating_workload_avg,
    rating_faculty_avg,
    -- Company-specific columns set to NULL for schools
    NULL::FLOAT as rating_atmosphere_avg,
    NULL::FLOAT as rating_supervision_avg,
    NULL::FLOAT as rating_tasks_avg
FROM schools

UNION ALL

SELECT
    id,
    name,
    city,
    description,
    ARRAY[sector] as tags, -- Wraps the single sector into an array to match schools' domains
    rating_avg,
    review_count,
    'COMPANY' as type,
    -- School-specific columns set to NULL for companies
    NULL::FLOAT as rating_courses_avg,
    NULL::FLOAT as rating_job_market_avg,
    NULL::FLOAT as rating_teaching_avg,
    NULL::FLOAT as rating_workload_avg,
    NULL::FLOAT as rating_faculty_avg,
    -- Company-specific ratings
    rating_atmosphere_avg,
    rating_supervision_avg,
    rating_tasks_avg
FROM companies;

-- ============================================================
-- INDEXES
-- ============================================================

CREATE INDEX idx_reviews_user       ON reviews (user_id);
CREATE INDEX idx_reviews_status     ON reviews (status);
CREATE INDEX idx_school_reviews     ON school_reviews (school_id);
CREATE INDEX idx_internship_reviews ON internship_reviews (company_id);
CREATE INDEX idx_forum_threads_school   ON forum_threads (school_id);
CREATE INDEX idx_forum_threads_company  ON forum_threads (company_id);
CREATE INDEX idx_forum_messages_thread  ON forum_messages (thread_id);
CREATE INDEX idx_likes_user             ON likes (user_id);
CREATE INDEX idx_reports_review         ON reports (review_id);
CREATE INDEX idx_reports_message        ON reports (message_id);

-- ============================================================
-- TEXTUAL AND GEOGRAPHIC SEARCH INDEXES
-- ============================================================
-- GIN Trigram indexes allow fast partial text matching (e.g., LIKE '%keyword%')
CREATE INDEX idx_schools_name_trgm   ON schools USING gin (name gin_trgm_ops);
CREATE INDEX idx_schools_city        ON schools (city);
-- GIN index allows PostgreSQL to search instantly inside the TEXT[] array
CREATE INDEX idx_schools_domains_gin ON schools USING gin (domains);

CREATE INDEX idx_companies_name_trgm ON companies USING gin (name gin_trgm_ops);
CREATE INDEX idx_companies_city      ON companies (city);
CREATE INDEX idx_companies_sector    ON companies (sector);

-- ============================================================
-- RATINGS INDEXES (SCHOOLS)
-- ============================================================
-- B-Tree indexes optimized for sorting and range filtering (exact, min/max, >, <)
-- Ordered by DESC because users typically want to see the highest ratings first.
CREATE INDEX idx_schools_rating_avg        ON schools (rating_avg DESC);
CREATE INDEX idx_schools_rating_courses    ON schools (rating_courses_avg DESC);
CREATE INDEX idx_schools_rating_job_market ON schools (rating_job_market_avg DESC);
CREATE INDEX idx_schools_rating_teaching   ON schools (rating_teaching_avg DESC);
CREATE INDEX idx_schools_rating_workload   ON schools (rating_workload_avg DESC);
CREATE INDEX idx_schools_rating_faculty    ON schools (rating_faculty_avg DESC);

-- ============================================================
-- RATINGS INDEXES (COMPANIES)
-- ============================================================
CREATE INDEX idx_companies_rating_avg         ON companies (rating_avg DESC);
CREATE INDEX idx_companies_rating_atmosphere  ON companies (rating_atmosphere_avg DESC);
CREATE INDEX idx_companies_rating_supervision ON companies (rating_supervision_avg DESC);
CREATE INDEX idx_companies_rating_tasks       ON companies (rating_tasks_avg DESC);