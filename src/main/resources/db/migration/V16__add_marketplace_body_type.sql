ALTER TABLE marketplace_listings
    ADD COLUMN body_type VARCHAR(40) NOT NULL DEFAULT 'UNKNOWN'
        CHECK (body_type IN ('SEDAN', 'SUV', 'COUPE', 'CONVERTIBLE', 'WAGON', 'VAN', 'OTHER', 'UNKNOWN'));

CREATE INDEX marketplace_listings_specs_idx
    ON marketplace_listings (fuel_type, transmission, drivetrain, body_type);
