ALTER TABLE reviews
DROP CONSTRAINT IF EXISTS chk_review_status;

ALTER TABLE reviews
    ALTER COLUMN status SET DEFAULT 'ACTIVE';

ALTER TABLE reviews
    ADD CONSTRAINT chk_review_status
        CHECK (status IN ('ACTIVE', 'FLAGGED', 'REMOVED'));