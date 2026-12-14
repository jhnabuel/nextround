-- 1. Remove the leftover global unique constraint on company_name
ALTER TABLE companies DROP CONSTRAINT IF EXISTS ukhj46lf87q00ohfd02njib276u;

-- 2. Index foreign keys (PostgreSQL doesn't do this automatically)
CREATE INDEX IF NOT EXISTS idx_companies_user          ON companies (user_id);
CREATE INDEX IF NOT EXISTS idx_job_applications_user    ON job_applications (user_id);
CREATE INDEX IF NOT EXISTS idx_job_applications_company ON job_applications (company_id);

-- 3. Interview stages
CREATE TABLE interview_stages (
                                  id                 UUID PRIMARY KEY,
                                  user_id            UUID                     NOT NULL,
                                  job_application_id UUID                     NOT NULL,
                                  stage_type         VARCHAR(30)              NOT NULL,
                                  label              VARCHAR(100),
                                  scheduled_at       TIMESTAMP(6) WITH TIME ZONE,
                                  status             VARCHAR(30)              NOT NULL,
                                  meeting_link       VARCHAR(500),
                                  feedback           TEXT,
                                  created_at         TIMESTAMP(6) WITH TIME ZONE NOT NULL,
                                  updated_at         TIMESTAMP(6) WITH TIME ZONE NOT NULL,

                                  CONSTRAINT fk_interview_stages_user
                                      FOREIGN KEY (user_id) REFERENCES users (id),
                                  CONSTRAINT fk_interview_stages_application
                                      FOREIGN KEY (job_application_id) REFERENCES job_applications (id) ON DELETE CASCADE,
                                  CONSTRAINT ck_interview_stages_type
                                      CHECK (stage_type IN ('RECRUITER_SCREEN','TECHNICAL','BEHAVIORAL','TAKE_HOME','ONSITE','FINAL','OFFER','OTHER')),
                                  CONSTRAINT ck_interview_stages_status
                                      CHECK (status IN ('SCHEDULED','COMPLETED','CANCELLED','NO_SHOW','RESCHEDULED'))
);

CREATE INDEX idx_interview_stages_application
    ON interview_stages (job_application_id);
CREATE INDEX idx_interview_stages_user_scheduled
    ON interview_stages (user_id, scheduled_at);