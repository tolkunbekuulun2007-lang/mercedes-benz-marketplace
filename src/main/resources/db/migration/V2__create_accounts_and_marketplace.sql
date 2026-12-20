CREATE TABLE user_accounts (
    id UUID PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' CHECK (role IN ('CUSTOMER', 'ADMIN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE marketplace_listings (
    id UUID PRIMARY KEY,
    seller_id UUID NOT NULL REFERENCES user_accounts(id),
    model_name VARCHAR(100) NOT NULL,
    year INTEGER NOT NULL CHECK (year BETWEEN 1950 AND 2100),
    mileage_km INTEGER NOT NULL CHECK (mileage_km >= 0),
    price NUMERIC(14, 2) NOT NULL CHECK (price > 0),
    currency CHAR(3) NOT NULL DEFAULT 'KGS',
    city VARCHAR(80) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'VERIFIED', 'REJECTED', 'SOLD')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verified_at TIMESTAMPTZ,
    verified_by UUID REFERENCES user_accounts(id)
);

CREATE INDEX marketplace_listings_status_created_idx ON marketplace_listings(status, created_at DESC);
CREATE INDEX marketplace_listings_model_idx ON marketplace_listings(model_name);

CREATE TABLE favorites (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    model_id UUID REFERENCES vehicle_models(id) ON DELETE CASCADE,
    listing_id UUID REFERENCES marketplace_listings(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT favorite_exactly_one_target CHECK (num_nonnulls(model_id, listing_id) = 1),
    CONSTRAINT favorite_unique_model UNIQUE (user_id, model_id),
    CONSTRAINT favorite_unique_listing UNIQUE (user_id, listing_id)
);

CREATE TABLE reviews (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    model_id UUID NOT NULL REFERENCES vehicle_models(id) ON DELETE CASCADE,
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PUBLISHED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT one_review_per_user_model UNIQUE (user_id, model_id)
);

CREATE TABLE rental_vehicles (
    id UUID PRIMARY KEY,
    model_name VARCHAR(100) NOT NULL,
    daily_rate NUMERIC(12, 2) NOT NULL CHECK (daily_rate > 0),
    currency CHAR(3) NOT NULL DEFAULT 'KGS',
    city VARCHAR(80) NOT NULL,
    image_url VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE rental_bookings (
    id UUID PRIMARY KEY,
    vehicle_id UUID NOT NULL REFERENCES rental_vehicles(id),
    user_id UUID NOT NULL REFERENCES user_accounts(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED', 'CONFIRMED', 'CANCELLED', 'COMPLETED')),
    total_price NUMERIC(14, 2) NOT NULL CHECK (total_price > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_date > start_date)
);

CREATE INDEX rental_booking_availability_idx ON rental_bookings(vehicle_id, start_date, end_date) WHERE status IN ('REQUESTED', 'CONFIRMED');

CREATE TABLE vehicle_configurations (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES user_accounts(id) ON DELETE CASCADE,
    model_id UUID NOT NULL REFERENCES vehicle_models(id),
    exterior_color VARCHAR(40) NOT NULL,
    wheel_style VARCHAR(40) NOT NULL,
    interior_style VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO rental_vehicles (id, model_name, daily_rate, currency, city, image_url) VALUES
('60000000-0000-0000-0000-000000000001', 'E-Class', 9500, 'KGS', 'Bishkek', 'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1200&q=80'),
('60000000-0000-0000-0000-000000000002', 'GLE', 12500, 'KGS', 'Bishkek', 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1200&q=80');
