ALTER TABLE rental_vehicles ADD COLUMN image_credit VARCHAR(300), ADD COLUMN image_source_url VARCHAR(700);
UPDATE rental_vehicles r SET image_credit = m.image_credit, image_source_url = m.image_source_url
FROM vehicle_models m WHERE r.image_url = m.image_url AND r.image_url IS NOT NULL;
