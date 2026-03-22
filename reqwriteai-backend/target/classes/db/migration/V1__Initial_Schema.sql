-- ================================================
-- V1__Initial_Schema.sql
-- ReqWriteAI — İlk Veritabanı Şeması
-- ================================================

-- UUID extension
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ===== KULLANICLAR =====
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'ANALYST',
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);

-- ===== PROJELER =====
CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(200) NOT NULL,
    description TEXT,
    owner_id UUID REFERENCES users(id) ON DELETE SET NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_projects_owner_id ON projects(owner_id);
CREATE INDEX idx_projects_status ON projects(status);

-- ===== GEREKSİNİMLER =====
CREATE TABLE requirements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    raw_text TEXT NOT NULL,
    version INTEGER NOT NULL DEFAULT 1,
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_requirements_project_id ON requirements(project_id);

-- ===== USER STORY =====
CREATE TABLE user_stories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    requirement_id UUID REFERENCES requirements(id) ON DELETE CASCADE,
    title VARCHAR(500) NOT NULL,
    as_a TEXT,
    i_want TEXT,
    so_that TEXT,
    priority VARCHAR(20),         -- MUST, SHOULD, COULD, WONT
    story_points INTEGER,
    status VARCHAR(20) NOT NULL DEFAULT 'BACKLOG',
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE user_story_acceptance_criteria (
    story_id UUID NOT NULL REFERENCES user_stories(id) ON DELETE CASCADE,
    acceptance_criteria TEXT
);

CREATE INDEX idx_user_stories_requirement_id ON user_stories(requirement_id);
CREATE INDEX idx_user_stories_status ON user_stories(status);

-- ===== SPRINT =====
CREATE TABLE sprints (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    duration_weeks INTEGER NOT NULL DEFAULT 2,
    start_date DATE,
    ai_suggestion TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE sprint_stories (
    sprint_id UUID NOT NULL REFERENCES sprints(id) ON DELETE CASCADE,
    story_id UUID NOT NULL REFERENCES user_stories(id) ON DELETE CASCADE,
    PRIMARY KEY (sprint_id, story_id)
);

-- ===== RISKLER =====
CREATE TABLE risks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    title VARCHAR(300) NOT NULL,
    description TEXT,
    impact VARCHAR(20),           -- HIGH, MEDIUM, LOW
    probability VARCHAR(20),
    mitigation TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ===== RAPORLAR =====
CREATE TABLE reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID REFERENCES projects(id) ON DELETE SET NULL,
    type VARCHAR(50) NOT NULL,    -- REQUIREMENT, WRITING, SPRINT, RISK
    format VARCHAR(20) NOT NULL,  -- PDF, DOCX, MARKDOWN
    file_path VARCHAR(500),
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ===== AUDIT LOG =====
CREATE SEQUENCE audit_log_seq START 1 INCREMENT 1;

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY DEFAULT nextval('audit_log_seq'),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    resource_id UUID,
    ip_address VARCHAR(45),
    user_agent TEXT,
    details JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);

-- ===== AI MODEL KONFIGÜRASYONU =====
CREATE TABLE ai_model_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    model_name VARCHAR(100) NOT NULL,
    endpoint_url VARCHAR(300),
    is_active BOOLEAN NOT NULL DEFAULT false,
    parameters JSONB,
    updated_by UUID REFERENCES users(id),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Varsayılan LLaMA modeli ekle
INSERT INTO ai_model_configs (model_name, endpoint_url, is_active, parameters)
VALUES (
    'llama3:8b-q4_0',
    'http://ollama:11434',
    true,
    '{"temperature": 0.3, "max_tokens": 4096, "top_p": 0.9}'
);
