ALTER TABLE promotions
    ADD COLUMN active BOOLEAN;

ALTER TABLE promotions
    ALTER COLUMN active SET NOT NULL;