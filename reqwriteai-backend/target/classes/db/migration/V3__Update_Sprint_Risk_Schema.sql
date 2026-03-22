-- Risks tablosuna updated_at ekle
ALTER TABLE risks ADD COLUMN updated_at TIMESTAMP DEFAULT NOW();

-- Sprints tablosuna eksik kolonları ekle
ALTER TABLE sprints ADD COLUMN goal TEXT;
ALTER TABLE sprints ADD COLUMN end_date DATE;
ALTER TABLE sprints ADD COLUMN status VARCHAR(20) DEFAULT 'PLANNED';
ALTER TABLE sprints ADD COLUMN updated_at TIMESTAMP DEFAULT NOW();
