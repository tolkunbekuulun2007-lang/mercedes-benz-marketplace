CREATE TABLE seller_profiles (
    user_id UUID PRIMARY KEY REFERENCES user_accounts(id),
    city VARCHAR(80) NOT NULL,
    biography VARCHAR(1000) NOT NULL,
    public_contact VARCHAR(200),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
