ALTER TABLE vehicle_models ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE user_accounts ADD COLUMN updated_at TIMESTAMPTZ;
UPDATE user_accounts SET updated_at = created_at;
ALTER TABLE user_accounts ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE rental_bookings ADD COLUMN updated_at TIMESTAMPTZ;
UPDATE rental_bookings SET updated_at = created_at;
ALTER TABLE rental_bookings ALTER COLUMN updated_at SET NOT NULL;
