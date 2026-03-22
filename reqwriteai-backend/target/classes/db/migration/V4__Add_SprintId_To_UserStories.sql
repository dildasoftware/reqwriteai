-- User Stories tablosuna sprint_id ekle
ALTER TABLE user_stories ADD COLUMN sprint_id UUID REFERENCES sprints(id);
