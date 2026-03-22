-- ================================================
-- V2__Make_Project_Optional_In_Requirements.sql
-- project_id nullable yapıldı — proje olmadan da
-- gereksinim analizi yapılabilsin
-- ================================================

ALTER TABLE requirements
    ALTER COLUMN project_id DROP NOT NULL;
