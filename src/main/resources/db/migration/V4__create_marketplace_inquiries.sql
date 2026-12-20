CREATE TABLE marketplace_inquiries (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL REFERENCES marketplace_listings(id) ON DELETE CASCADE,
    buyer_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    message VARCHAR(1200) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX marketplace_inquiries_listing_idx ON marketplace_inquiries(listing_id, created_at DESC);
