-- Add updated_at column to projects for Hibernate validation
ALTER TABLE projects
    ADD COLUMN IF NOT EXISTS updated_at timestamptz DEFAULT now();
