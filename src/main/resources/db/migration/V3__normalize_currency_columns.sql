ALTER TABLE marketplace_listings
    ALTER COLUMN currency TYPE VARCHAR(3) USING currency::VARCHAR(3);

ALTER TABLE rental_vehicles
    ALTER COLUMN currency TYPE VARCHAR(3) USING currency::VARCHAR(3);
