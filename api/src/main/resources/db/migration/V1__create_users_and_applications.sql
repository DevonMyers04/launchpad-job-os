CREATE TABLE users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name  VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE applications (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    company       VARCHAR(255) NOT NULL,
    role_title    VARCHAR(255) NOT NULL,
    location      VARCHAR(255),
    job_url       VARCHAR(2048),
    source        VARCHAR(20)  NOT NULL DEFAULT 'OTHER'
                  CHECK (source IN ('LINKEDIN', 'COMPANY_SITE', 'REFERRAL', 'OTHER')),
    status        VARCHAR(20)  NOT NULL DEFAULT 'SAVED'
                  CHECK (status IN ('SAVED', 'APPLIED', 'ASSESSMENT', 'INTERVIEW', 'OFFER', 'REJECTED')),
    process_type  VARCHAR(30)  NOT NULL DEFAULT 'UNKNOWN'
                  CHECK (process_type IN ('LEETCODE_OA', 'TAKE_HOME', 'WORK_SAMPLE', 'PAIR_PROGRAMMING', 'BEHAVIORAL_FIRST', 'UNKNOWN')),
    salary_range  VARCHAR(255),
    date_applied  DATE,
    deadline_at   TIMESTAMPTZ,
    deadline_label VARCHAR(255),
    notes         TEXT,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_applications_user_status ON applications (user_id, status);
CREATE INDEX idx_applications_deadline    ON applications (deadline_at);