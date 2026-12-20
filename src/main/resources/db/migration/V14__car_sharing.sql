CREATE TABLE sharing_vehicles (
    id UUID PRIMARY KEY,
    model_name VARCHAR(140) NOT NULL,
    generation VARCHAR(20) NOT NULL,
    model_year INTEGER NOT NULL CHECK (model_year BETWEEN 2000 AND 2035),
    city VARCHAR(80) NOT NULL,
    transmission VARCHAR(30) NOT NULL,
    category VARCHAR(30) NOT NULL,
    hourly_rate NUMERIC(12,2) NOT NULL CHECK (hourly_rate > 0),
    daily_rate NUMERIC(12,2) NOT NULL CHECK (daily_rate > 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'KGS',
    image_url VARCHAR(700),
    image_alt VARCHAR(200) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    with_driver BOOLEAN NOT NULL DEFAULT TRUE,
    driver_hourly_fee NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (driver_hourly_fee >= 0),
    custom_edition BOOLEAN NOT NULL DEFAULT FALSE
);

INSERT INTO sharing_vehicles (id, model_name, generation, model_year, city, transmission, category, hourly_rate, daily_rate, currency, image_url, image_alt, available, with_driver, driver_hourly_fee, custom_edition)
VALUES
('71000000-0000-0000-0000-000000000001','Mercedes-AMG S 63','W222',2018,'Bishkek','Automatic','Sedan',4500,28000,'KGS','https://upload.wikimedia.org/wikipedia/commons/c/cb/Mercedes-AMG_S63_W222_black_%281%29.jpg','Black Mercedes-AMG S 63 W222',TRUE,TRUE,1500,FALSE),
('71000000-0000-0000-0000-000000000002','Mercedes-AMG G 63','W463A',2022,'Bishkek','Automatic','SUV',5500,35000,'KGS','https://upload.wikimedia.org/wikipedia/commons/a/a7/Merceceds-AMG_G_63_W463A_black_%281%29.jpg','Black Mercedes-AMG G 63 W463A',TRUE,TRUE,1500,FALSE),
('71000000-0000-0000-0000-000000000003','Mercedes-Benz V-Class · Maybach-style luxury conversion','W447',2021,'Bishkek','Automatic','Luxury van',6500,42000,'KGS',NULL,'Custom V-Class luxury edition photograph unavailable',TRUE,TRUE,1500,TRUE);

CREATE TABLE sharing_bookings (
    id UUID PRIMARY KEY,
    vehicle_id UUID NOT NULL REFERENCES sharing_vehicles(id),
    user_id UUID NOT NULL REFERENCES user_accounts(id),
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    pickup_location VARCHAR(240) NOT NULL,
    with_driver BOOLEAN NOT NULL DEFAULT FALSE,
    total_price NUMERIC(14,2) NOT NULL CHECK (total_price > 0),
    currency VARCHAR(3) NOT NULL DEFAULT 'KGS',
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED','CONFIRMED','CANCELLED','REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_at > start_at)
);
CREATE INDEX sharing_bookings_vehicle_time_idx ON sharing_bookings(vehicle_id, start_at, end_at, status);
CREATE INDEX sharing_bookings_user_idx ON sharing_bookings(user_id, created_at DESC);

CREATE TABLE sharing_favorites (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id),
    vehicle_id UUID NOT NULL REFERENCES sharing_vehicles(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, vehicle_id)
);
