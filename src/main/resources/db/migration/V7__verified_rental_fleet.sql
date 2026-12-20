ALTER TABLE rental_vehicles
    ADD COLUMN generation VARCHAR(40),
    ADD COLUMN edition_note VARCHAR(500),
    ADD COLUMN weekly_rate NUMERIC(12, 2),
    ADD COLUMN monthly_rate NUMERIC(12, 2),
    ADD COLUMN specifications TEXT,
    ADD COLUMN rental_conditions TEXT,
    ADD COLUMN contact_information VARCHAR(200);

-- Retain the original records for booking history, but remove the unrelated fleet from public inventory.
UPDATE rental_vehicles SET active = FALSE;

INSERT INTO rental_vehicles
    (id, model_name, daily_rate, currency, city, image_url, active, generation, edition_note,
     weekly_rate, monthly_rate, specifications, rental_conditions, contact_information)
VALUES
    ('60000000-0000-0000-0000-000000000011', 'Mercedes-AMG S 63', 28000, 'KGS', 'Bishkek',
     'https://upload.wikimedia.org/wikipedia/commons/c/cb/Mercedes-AMG_S63_W222_black_%281%29.jpg', TRUE,
     'W222', 'Black Mercedes-AMG S 63, W222 generation (2013–2020).', 182000, 720000,
     'Generation: W222 · Body: luxury saloon · Exterior: black · AMG S 63',
     'Valid driving licence and identity document required. Fuel and security deposit are agreed before confirmation. Booking requests are subject to availability.',
     'Bishkek rental desk · Submit a booking request on this page'),
    ('60000000-0000-0000-0000-000000000012', 'Mercedes-AMG G 63', 35000, 'KGS', 'Bishkek',
     'https://upload.wikimedia.org/wikipedia/commons/a/a7/Merceceds-AMG_G_63_W463A_black_%281%29.jpg', TRUE,
     'W463A', 'Black Mercedes-AMG G 63, W463A generation (2018–2024).', 227500, 900000,
     'Generation: W463A · Body: luxury off-road SUV · Exterior: black · AMG G 63',
     'Valid driving licence and identity document required. Fuel and security deposit are agreed before confirmation. Booking requests are subject to availability.',
     'Bishkek rental desk · Submit a booking request on this page'),
    ('60000000-0000-0000-0000-000000000013', 'Mercedes-Benz V-Class · Maybach-style luxury conversion', 42000, 'KGS', 'Bishkek',
     NULL, TRUE, 'W447', 'Independent luxury conversion/custom edition; not represented as a factory Mercedes-Maybach model.', 273000, 1080000,
     'Generation: V-Class W447 · Body: luxury passenger van · Maybach-style interior conversion (custom edition)',
     'Valid driving licence and identity document required. Fuel and security deposit are agreed before confirmation. Booking requests are subject to availability.',
     'Bishkek rental desk · Submit a booking request on this page');

CREATE INDEX rental_vehicles_active_idx ON rental_vehicles(active, model_name);
