ALTER TABLE rental_vehicles ADD COLUMN delivery_fee NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (delivery_fee >= 0);
UPDATE rental_vehicles SET delivery_fee = 2500 WHERE active = TRUE;
ALTER TABLE rental_bookings ADD COLUMN delivery_requested BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN delivery_fee NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (delivery_fee >= 0);

CREATE TABLE rental_reviews (
    id UUID PRIMARY KEY,
    vehicle_id UUID NOT NULL REFERENCES rental_vehicles(id),
    user_id UUID NOT NULL REFERENCES user_accounts(id),
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','PUBLISHED','REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (vehicle_id, user_id)
);
CREATE INDEX rental_reviews_vehicle_status_idx ON rental_reviews(vehicle_id, status);
