ALTER TABLE marketplace_listings
    ADD COLUMN engine_cc INTEGER CHECK (engine_cc >= 0),
    ADD COLUMN fuel_type VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN transmission VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN drivetrain VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN vehicle_condition VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN updated_at TIMESTAMPTZ;
UPDATE marketplace_listings SET updated_at = created_at;
ALTER TABLE marketplace_listings ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE marketplace_listings DROP CONSTRAINT marketplace_listings_status_check;
ALTER TABLE marketplace_listings ADD CONSTRAINT marketplace_listings_status_check
    CHECK (status IN ('PENDING', 'VERIFIED', 'REJECTED', 'SOLD', 'ARCHIVED'));

CREATE TABLE listing_photos (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL REFERENCES marketplace_listings(id) ON DELETE CASCADE,
    content_type VARCHAR(40) NOT NULL,
    image_data BYTEA NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX listing_photos_listing_idx ON listing_photos(listing_id, created_at);
