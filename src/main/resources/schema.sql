-- Mercedes Premium Marketplace standalone PostgreSQL schema and starter records.
-- Generated in Flyway version order from the checked-in migrations.
-- Use this only for a fresh database; normal application startup applies Flyway migrations.


-- Source migration: V1__create_vehicle_catalog.sql
CREATE TABLE vehicle_models (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    model_name VARCHAR(100) NOT NULL,
    category VARCHAR(60) NOT NULL,
    body_type VARCHAR(40) NOT NULL,
    description_en TEXT NOT NULL,
    description_ru TEXT NOT NULL,
    description_ky TEXT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    electric BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO vehicle_models (id, slug, model_name, category, body_type, description_en, description_ru, description_ky, image_url, electric, active) VALUES
('50000000-0000-0000-0000-000000000001', 'eqs', 'EQS', 'Electric', 'Saloon', 'A fully electric luxury saloon shaped around serene comfort and progressive design.', 'Полностью электрический роскошный седан, созданный для спокойного комфорта и современного дизайна.', 'Тынч комфорт жана заманбап дизайн үчүн жаратылган толук электр люкс седаны.', 'https://images.unsplash.com/photo-1618843479618-39b6e5a2c06f?auto=format&fit=crop&w=1500&q=85', TRUE, TRUE),
('50000000-0000-0000-0000-000000000002', 'e-class', 'E-Class', 'Sedan', 'Saloon', 'A confident executive saloon balancing comfort, technology and everyday versatility.', 'Представительский седан, сочетающий комфорт, технологии и универсальность на каждый день.', 'Комфортту, технологияны жана күнүмдүк ыңгайлуулукту айкалыштырган бизнес седан.', 'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1500&q=85', FALSE, TRUE),
('50000000-0000-0000-0000-000000000003', 'g-class', 'G-Class', 'SUV', 'Off-road', 'An unmistakable off-road icon with a distinctive character and purposeful design.', 'Легендарный внедорожник с узнаваемым характером и функциональным дизайном.', 'Өзгөчө мүнөзү жана максаттуу дизайны менен таанымал жол тандабас легенда.', 'https://images.unsplash.com/photo-1520031441872-265e4ff70366?auto=format&fit=crop&w=1500&q=85', FALSE, TRUE),
('50000000-0000-0000-0000-000000000004', 'eqe-suv', 'EQE SUV', 'Electric', 'SUV', 'Electric versatility meets refined space in a confident all-electric SUV.', 'Электрическая универсальность и продуманное пространство в современном внедорожнике.', 'Заманбап электр жол тандабаста кенендик жана ар тараптуулук.', 'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=1500&q=85', TRUE, TRUE),
('50000000-0000-0000-0000-000000000005', 'c-class', 'C-Class', 'Sedan', 'Saloon', 'An elegant saloon with a contemporary spirit and engaging character.', 'Элегантный седан с современным характером и выразительным стилем.', 'Заманбап мүнөзү жана көркөм стили бар элеганттуу седан.', 'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=1500&q=85', FALSE, TRUE),
('50000000-0000-0000-0000-000000000006', 'gle', 'GLE', 'SUV', 'SUV', 'A spacious SUV designed for composed journeys and confident capability.', 'Просторный внедорожник для уверенных поездок и комфортных путешествий.', 'Ишенимдүү жана ыңгайлуу сапарлар үчүн кенен жол тандабас.', 'https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1500&q=85', FALSE, TRUE);


-- Source migration: V2__create_accounts_and_marketplace.sql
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


-- Source migration: V3__normalize_currency_columns.sql
ALTER TABLE marketplace_listings
    ALTER COLUMN currency TYPE VARCHAR(3) USING currency::VARCHAR(3);

ALTER TABLE rental_vehicles
    ALTER COLUMN currency TYPE VARCHAR(3) USING currency::VARCHAR(3);


-- Source migration: V4__create_marketplace_inquiries.sql
CREATE TABLE marketplace_inquiries (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL REFERENCES marketplace_listings(id) ON DELETE CASCADE,
    buyer_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    message VARCHAR(1200) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX marketplace_inquiries_listing_idx ON marketplace_inquiries(listing_id, created_at DESC);


-- Source migration: V5__catalog_generations_and_hero_models.sql
ALTER TABLE vehicle_models
    ADD COLUMN model_family VARCHAR(80),
    ADD COLUMN generation VARCHAR(80),
    ADD COLUMN production_period VARCHAR(40),
    ADD COLUMN image_credit VARCHAR(300),
    ADD COLUMN image_source_url VARCHAR(700);

ALTER TABLE vehicle_models ALTER COLUMN image_url DROP NOT NULL;

UPDATE vehicle_models SET model_family = CASE slug
    WHEN 'eqs' THEN 'EQS'
    WHEN 'e-class' THEN 'E-Class'
    WHEN 'g-class' THEN 'G-Class'
    WHEN 'eqe-suv' THEN 'EQE SUV'
    WHEN 'c-class' THEN 'C-Class'
    WHEN 'gle' THEN 'GLE'
END;

UPDATE vehicle_models
SET generation = CASE slug
        WHEN 'eqs' THEN 'V297'
        WHEN 'e-class' THEN 'W214'
        WHEN 'g-class' THEN 'W463A'
        WHEN 'eqe-suv' THEN 'X294'
        WHEN 'c-class' THEN 'W206'
        WHEN 'gle' THEN 'W167'
    END,
    production_period = CASE slug
        WHEN 'eqs' THEN '2021–present'
        WHEN 'e-class' THEN '2023–present'
        WHEN 'g-class' THEN '2018–2024'
        WHEN 'eqe-suv' THEN '2022–present'
        WHEN 'c-class' THEN '2021–present'
        WHEN 'gle' THEN '2019–present'
    END,
    image_url = NULL,
    image_source_url = NULL,
    image_credit = NULL;

ALTER TABLE vehicle_models ALTER COLUMN model_family SET NOT NULL;

INSERT INTO vehicle_models (
    id, slug, model_name, category, model_family, generation, production_period,
    body_type, description_en, description_ru, description_ky,
    image_url, image_credit, image_source_url, electric, active
) VALUES
('50000000-0000-0000-0000-000000000007', 's63-amg-w222', 'Mercedes-AMG S 63', 'AMG', 'S-Class', 'W222', '2013–2020',
 'Saloon',
 'The W222 S 63 combines the long-distance comfort of the S-Class with AMG performance. This entry refers specifically to the W222 generation.',
 'S 63 поколения W222 сочетает комфорт S-Класса для дальних поездок с динамикой AMG. Эта карточка относится именно к поколению W222.',
 'W222 муундагы S 63 алыс сапардагы S-Class ыңгайлуулугун AMG динамикасы менен айкалыштырат. Бул карточка W222 муунуна гана тиешелүү.',
 'https://upload.wikimedia.org/wikipedia/commons/c/cb/Mercedes-AMG_S63_W222_black_%281%29.jpg',
 'Damian B Oh · CC BY-SA 4.0',
 'https://commons.wikimedia.org/wiki/File:Mercedes-AMG_S63_W222_black_(1).jpg', FALSE, TRUE),
('50000000-0000-0000-0000-000000000008', 'g63-w463a', 'Mercedes-AMG G 63', 'AMG', 'G-Class', 'W463A', '2018–2024',
 'Off-road SUV',
 'The W463A G 63 pairs the G-Class silhouette and ladder-frame off-road architecture with AMG-specific performance equipment. This entry refers to the 2018–2024 generation.',
 'G 63 поколения W463A сочетает силуэт G-Класса и рамную внедорожную архитектуру с оборудованием AMG. Эта карточка относится к поколению 2018–2024 годов.',
 'W463A муундагы G 63 G-Class формасын жана рамалуу жол тандабас түзүлүшүн AMG жабдуулары менен айкалыштырат. Бул карточка 2018–2024-жылдардагы муунга тиешелүү.',
 'https://upload.wikimedia.org/wikipedia/commons/a/a7/Merceceds-AMG_G_63_W463A_black_%281%29.jpg',
 'Damian B Oh · CC BY-SA 4.0',
 'https://commons.wikimedia.org/wiki/File:Merceceds-AMG_G_63_W463A_black_(1).jpg', FALSE, TRUE);


-- Source migration: V6__seed_model_generations.sql
-- Generation-specific catalogue records. Specs and media remain blank until their source is verified.
INSERT INTO vehicle_models (
 id, slug, model_name, category, model_family, generation, production_period, body_type,
 description_en, description_ru, description_ky, image_url, image_credit, image_source_url, electric, active
) VALUES
('50000000-0000-0000-0000-000000000020', 'a-class-w168', 'Mercedes-Benz A-Class', 'A-Class', 'A-Class', 'W168', '1997–2004', 'Hatchback', 'Mercedes-Benz A-Class belongs to the W168 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz A-Class относится к серии W168. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz A-Class W168 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000021', 'a-class-w169', 'Mercedes-Benz A-Class', 'A-Class', 'A-Class', 'W169', '2004–2012', 'Hatchback', 'Mercedes-Benz A-Class belongs to the W169 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz A-Class относится к серии W169. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz A-Class W169 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000022', 'a-class-w176', 'Mercedes-Benz A-Class', 'A-Class', 'A-Class', 'W176', '2012–2018', 'Hatchback', 'Mercedes-Benz A-Class belongs to the W176 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz A-Class относится к серии W176. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz A-Class W176 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000023', 'a-class-w177', 'Mercedes-Benz A-Class', 'A-Class', 'A-Class', 'W177', '2018–2025', 'Hatchback', 'Mercedes-Benz A-Class belongs to the W177 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz A-Class относится к серии W177. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz A-Class W177 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000024', 'b-class-w245', 'Mercedes-Benz B-Class', 'B-Class', 'B-Class', 'W245', '2005–2011', 'Compact MPV', 'Mercedes-Benz B-Class belongs to the W245 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz B-Class относится к серии W245. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz B-Class W245 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000025', 'b-class-w246', 'Mercedes-Benz B-Class', 'B-Class', 'B-Class', 'W246', '2011–2018', 'Compact MPV', 'Mercedes-Benz B-Class belongs to the W246 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz B-Class относится к серии W246. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz B-Class W246 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000026', 'b-class-w247', 'Mercedes-Benz B-Class', 'B-Class', 'B-Class', 'W247', '2018–2025', 'Compact MPV', 'Mercedes-Benz B-Class belongs to the W247 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz B-Class относится к серии W247. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz B-Class W247 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000027', 'c-class-w202', 'Mercedes-Benz C-Class', 'C-Class', 'C-Class', 'W202', '1993–2000', 'Saloon', 'Mercedes-Benz C-Class belongs to the W202 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz C-Class относится к серии W202. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz C-Class W202 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000028', 'c-class-w203', 'Mercedes-Benz C-Class', 'C-Class', 'C-Class', 'W203', '2000–2007', 'Saloon', 'Mercedes-Benz C-Class belongs to the W203 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz C-Class относится к серии W203. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz C-Class W203 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000029', 'c-class-w204', 'Mercedes-Benz C-Class', 'C-Class', 'C-Class', 'W204', '2007–2014', 'Saloon', 'Mercedes-Benz C-Class belongs to the W204 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz C-Class относится к серии W204. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz C-Class W204 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000030', 'c-class-w205', 'Mercedes-Benz C-Class', 'C-Class', 'C-Class', 'W205', '2014–2021', 'Saloon', 'Mercedes-Benz C-Class belongs to the W205 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz C-Class относится к серии W205. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz C-Class W205 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000031', 'e-class-w124', 'Mercedes-Benz E-Class', 'E-Class', 'E-Class', 'W124', '1984–1995', 'Saloon', 'Mercedes-Benz E-Class belongs to the W124 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz E-Class относится к серии W124. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz E-Class W124 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000032', 'e-class-w210', 'Mercedes-Benz E-Class', 'E-Class', 'E-Class', 'W210', '1995–2002', 'Saloon', 'Mercedes-Benz E-Class belongs to the W210 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz E-Class относится к серии W210. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz E-Class W210 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000033', 'e-class-w211', 'Mercedes-Benz E-Class', 'E-Class', 'E-Class', 'W211', '2002–2009', 'Saloon', 'Mercedes-Benz E-Class belongs to the W211 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz E-Class относится к серии W211. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz E-Class W211 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000034', 'e-class-w212', 'Mercedes-Benz E-Class', 'E-Class', 'E-Class', 'W212', '2009–2016', 'Saloon', 'Mercedes-Benz E-Class belongs to the W212 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz E-Class относится к серии W212. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz E-Class W212 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000035', 'e-class-w213', 'Mercedes-Benz E-Class', 'E-Class', 'E-Class', 'W213', '2016–2023', 'Saloon', 'Mercedes-Benz E-Class belongs to the W213 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz E-Class относится к серии W213. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz E-Class W213 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000036', 's-class-w126', 'Mercedes-Benz S-Class', 'S-Class', 'S-Class', 'W126', '1979–1991', 'Saloon', 'Mercedes-Benz S-Class belongs to the W126 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class относится к серии W126. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class W126 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000037', 's-class-w140', 'Mercedes-Benz S-Class', 'S-Class', 'S-Class', 'W140', '1991–1998', 'Saloon', 'Mercedes-Benz S-Class belongs to the W140 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class относится к серии W140. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class W140 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000038', 's-class-w220', 'Mercedes-Benz S-Class', 'S-Class', 'S-Class', 'W220', '1998–2005', 'Saloon', 'Mercedes-Benz S-Class belongs to the W220 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class относится к серии W220. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class W220 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000039', 's-class-w221', 'Mercedes-Benz S-Class', 'S-Class', 'S-Class', 'W221', '2005–2013', 'Saloon', 'Mercedes-Benz S-Class belongs to the W221 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class относится к серии W221. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class W221 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000040', 's-class-w222', 'Mercedes-Benz S-Class', 'S-Class', 'S-Class', 'W222', '2013–2020', 'Saloon', 'Mercedes-Benz S-Class belongs to the W222 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class относится к серии W222. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class W222 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000041', 's-class-w223', 'Mercedes-Benz S-Class', 'S-Class', 'S-Class', 'W223', '2020–present', 'Saloon', 'Mercedes-Benz S-Class belongs to the W223 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class относится к серии W223. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class W223 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000042', 'cla-c117', 'Mercedes-Benz CLA', 'CLA', 'CLA', 'C117', '2013–2019', 'Four-door coupé', 'Mercedes-Benz CLA belongs to the C117 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLA относится к серии C117. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLA C117 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000043', 'cla-c118', 'Mercedes-Benz CLA', 'CLA', 'CLA', 'C118', '2019–2025', 'Four-door coupé', 'Mercedes-Benz CLA belongs to the C118 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLA относится к серии C118. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLA C118 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000044', 'cla-c174', 'Mercedes-Benz CLA', 'CLA', 'CLA', 'C174', '2025–present', 'Four-door coupé', 'Mercedes-Benz CLA belongs to the C174 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLA относится к серии C174. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLA C174 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000045', 'cls-c219', 'Mercedes-Benz CLS', 'CLS', 'CLS', 'C219', '2004–2010', 'Four-door coupé', 'Mercedes-Benz CLS belongs to the C219 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLS относится к серии C219. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLS C219 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000046', 'cls-c218', 'Mercedes-Benz CLS', 'CLS', 'CLS', 'C218', '2010–2018', 'Four-door coupé', 'Mercedes-Benz CLS belongs to the C218 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLS относится к серии C218. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLS C218 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000047', 'cls-c257', 'Mercedes-Benz CLS', 'CLS', 'CLS', 'C257', '2018–2023', 'Four-door coupé', 'Mercedes-Benz CLS belongs to the C257 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLS относится к серии C257. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLS C257 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000048', 'cle-c236', 'Mercedes-Benz CLE', 'CLE', 'CLE', 'C236', '2023–present', 'Coupé', 'Mercedes-Benz CLE belongs to the C236 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLE относится к серии C236. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLE C236 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000049', 'cle-a236', 'Mercedes-Benz CLE Cabriolet', 'Roadster/Convertible', 'CLE', 'A236', '2024–present', 'Cabriolet', 'Mercedes-Benz CLE Cabriolet belongs to the A236 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz CLE Cabriolet относится к серии A236. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz CLE Cabriolet A236 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000050', 'gla-x156', 'Mercedes-Benz GLA', 'GLA', 'GLA', 'X156', '2013–2020', 'SUV', 'Mercedes-Benz GLA belongs to the X156 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLA относится к серии X156. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLA X156 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000051', 'gla-h247', 'Mercedes-Benz GLA', 'GLA', 'GLA', 'H247', '2020–present', 'SUV', 'Mercedes-Benz GLA belongs to the H247 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLA относится к серии H247. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLA H247 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000052', 'glb-x247', 'Mercedes-Benz GLB', 'GLB', 'GLB', 'X247', '2019–present', 'SUV', 'Mercedes-Benz GLB belongs to the X247 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLB относится к серии X247. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLB X247 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000053', 'glc-x253', 'Mercedes-Benz GLC', 'GLC', 'GLC', 'X253', '2015–2022', 'SUV', 'Mercedes-Benz GLC belongs to the X253 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLC относится к серии X253. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLC X253 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000054', 'glc-x254', 'Mercedes-Benz GLC', 'GLC', 'GLC', 'X254', '2022–present', 'SUV', 'Mercedes-Benz GLC belongs to the X254 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLC относится к серии X254. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLC X254 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000055', 'gle-w166', 'Mercedes-Benz GLE', 'GLE', 'GLE', 'W166', '2015–2019', 'SUV', 'Mercedes-Benz GLE belongs to the W166 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLE относится к серии W166. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLE W166 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000056', 'gls-x166', 'Mercedes-Benz GLS', 'GLS', 'GLS', 'X166', '2015–2019', 'SUV', 'Mercedes-Benz GLS belongs to the X166 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLS относится к серии X166. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLS X166 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000057', 'gls-x167', 'Mercedes-Benz GLS', 'GLS', 'GLS', 'X167', '2019–present', 'SUV', 'Mercedes-Benz GLS belongs to the X167 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz GLS относится к серии X167. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz GLS X167 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000058', 'g-class-w460', 'Mercedes-Benz G-Class', 'Classic', 'G-Class', 'W460', '1979–1992', 'Off-road SUV', 'Mercedes-Benz G-Class belongs to the W460 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz G-Class относится к серии W460. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz G-Class W460 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000059', 'g-class-w461', 'Mercedes-Benz G-Class', 'Classic', 'G-Class', 'W461', '1992–2018', 'Off-road SUV', 'Mercedes-Benz G-Class belongs to the W461 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz G-Class относится к серии W461. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz G-Class W461 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000060', 'g-class-w463', 'Mercedes-Benz G-Class', 'Classic', 'G-Class', 'W463', '1990–2018', 'Off-road SUV', 'Mercedes-Benz G-Class belongs to the W463 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz G-Class относится к серии W463. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz G-Class W463 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000061', 'g-class-w465', 'Mercedes-Benz G-Class', 'G-Class', 'G-Class', 'W465', '2024–present', 'Off-road SUV', 'Mercedes-Benz G-Class belongs to the W465 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz G-Class относится к серии W465. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz G-Class W465 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000062', 'v-class-w638', 'Mercedes-Benz V-Class', 'V-Class', 'V-Class', 'W638', '1996–2003', 'Passenger van', 'Mercedes-Benz V-Class belongs to the W638 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz V-Class относится к серии W638. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz V-Class W638 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000063', 'v-class-w639', 'Mercedes-Benz V-Class', 'V-Class', 'V-Class', 'W639', '2003–2014', 'Passenger van', 'Mercedes-Benz V-Class belongs to the W639 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz V-Class относится к серии W639. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz V-Class W639 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000064', 'v-class-w447', 'Mercedes-Benz V-Class', 'V-Class', 'V-Class', 'W447', '2014–present', 'Passenger van', 'Mercedes-Benz V-Class belongs to the W447 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz V-Class относится к серии W447. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz V-Class W447 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000065', 't-class-w420', 'Mercedes-Benz T-Class', 'T-Class', 'T-Class', 'W420', '2022–2024', 'Passenger van', 'Mercedes-Benz T-Class belongs to the W420 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz T-Class относится к серии W420. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz T-Class W420 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000066', 'eqa-h243', 'Mercedes-Benz EQA', 'EQA', 'EQA', 'H243', '2021–present', 'Electric SUV', 'Mercedes-Benz EQA belongs to the H243 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz EQA относится к серии H243. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz EQA H243 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000067', 'eqb-x243', 'Mercedes-Benz EQB', 'EQB', 'EQB', 'X243', '2021–present', 'Electric SUV', 'Mercedes-Benz EQB belongs to the X243 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz EQB относится к серии X243. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz EQB X243 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000068', 'eqc-n293', 'Mercedes-Benz EQC', 'EQC', 'EQC', 'N293', '2019–2023', 'Electric SUV', 'Mercedes-Benz EQC belongs to the N293 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz EQC относится к серии N293. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz EQC N293 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000069', 'eqe-v295', 'Mercedes-Benz EQE', 'EQE', 'EQE', 'V295', '2022–present', 'Electric saloon', 'Mercedes-Benz EQE belongs to the V295 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz EQE относится к серии V295. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz EQE V295 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000070', 'eqs-suv-x296', 'Mercedes-Benz EQS SUV', 'EQS SUV', 'EQS SUV', 'X296', '2022–present', 'Electric SUV', 'Mercedes-Benz EQS SUV belongs to the X296 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz EQS SUV относится к серии X296. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz EQS SUV X296 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000071', 'amg-c63-w205', 'Mercedes-AMG C 63', 'AMG', 'C-Class', 'W205', '2015–2021', 'AMG saloon', 'Mercedes-AMG C 63 belongs to the W205 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG C 63 относится к серии W205. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG C 63 W205 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000072', 'amg-c63-w206', 'Mercedes-AMG C 63 S E PERFORMANCE', 'AMG', 'C-Class', 'W206', '2023–present', 'AMG saloon', 'Mercedes-AMG C 63 S E PERFORMANCE belongs to the W206 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG C 63 S E PERFORMANCE относится к серии W206. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG C 63 S E PERFORMANCE W206 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000073', 'amg-e63-w213', 'Mercedes-AMG E 63', 'AMG', 'E-Class', 'W213', '2016–2023', 'AMG saloon', 'Mercedes-AMG E 63 belongs to the W213 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG E 63 относится к серии W213. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG E 63 W213 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000074', 'amg-gt-c190', 'Mercedes-AMG GT', 'AMG', 'AMG GT', 'C190', '2014–2021', 'Sports car', 'Mercedes-AMG GT belongs to the C190 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG GT относится к серии C190. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG GT C190 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000075', 'amg-gt-x290', 'Mercedes-AMG GT 4-Door Coupé', 'AMG', 'AMG GT', 'X290', '2018–2023', 'Four-door coupé', 'Mercedes-AMG GT 4-Door Coupé belongs to the X290 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG GT 4-Door Coupé относится к серии X290. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG GT 4-Door Coupé X290 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000076', 'amg-gt-c192', 'Mercedes-AMG GT Coupé', 'AMG', 'AMG GT', 'C192', '2023–present', 'Sports car', 'Mercedes-AMG GT Coupé belongs to the C192 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG GT Coupé относится к серии C192. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG GT Coupé C192 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000077', 'amg-s65-w222', 'Mercedes-AMG S 65', 'AMG', 'S-Class', 'W222', '2014–2020', 'AMG saloon', 'Mercedes-AMG S 65 belongs to the W222 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG S 65 относится к серии W222. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG S 65 W222 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000078', 'maybach-s-x222', 'Mercedes-Maybach S-Class', 'Mercedes-Maybach', 'S-Class', 'X222', '2014–2020', 'Saloon', 'Mercedes-Maybach S-Class belongs to the X222 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Maybach S-Class относится к серии X222. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Maybach S-Class X222 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000079', 'maybach-s-z223', 'Mercedes-Maybach S-Class', 'Mercedes-Maybach', 'S-Class', 'Z223', '2021–present', 'Saloon', 'Mercedes-Maybach S-Class belongs to the Z223 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Maybach S-Class относится к серии Z223. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Maybach S-Class Z223 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000080', 'maybach-gls-x167', 'Mercedes-Maybach GLS', 'Mercedes-Maybach', 'GLS', 'X167', '2020–present', 'SUV', 'Mercedes-Maybach GLS belongs to the X167 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Maybach GLS относится к серии X167. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Maybach GLS X167 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000081', 'maybach-sl-r232', 'Mercedes-Maybach SL 680', 'Mercedes-Maybach', 'SL', 'R232', '2024–present', 'Roadster', 'Mercedes-Maybach SL 680 belongs to the R232 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Maybach SL 680 относится к серии R232. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Maybach SL 680 R232 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000082', 'slk-r170', 'Mercedes-Benz SLK', 'Roadster/Convertible', 'SLK', 'R170', '1996–2004', 'Roadster', 'Mercedes-Benz SLK belongs to the R170 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz SLK относится к серии R170. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz SLK R170 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000083', 'slk-r171', 'Mercedes-Benz SLK', 'Roadster/Convertible', 'SLK', 'R171', '2004–2011', 'Roadster', 'Mercedes-Benz SLK belongs to the R171 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz SLK относится к серии R171. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz SLK R171 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000084', 'slk-r172', 'Mercedes-Benz SLK / SLC', 'Roadster/Convertible', 'SLK', 'R172', '2011–2020', 'Roadster', 'Mercedes-Benz SLK / SLC belongs to the R172 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz SLK / SLC относится к серии R172. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz SLK / SLC R172 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000085', 'sl-r230', 'Mercedes-Benz SL', 'Roadster/Convertible', 'SL', 'R230', '2001–2011', 'Roadster', 'Mercedes-Benz SL belongs to the R230 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz SL относится к серии R230. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz SL R230 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000086', 'sl-r231', 'Mercedes-Benz SL', 'Roadster/Convertible', 'SL', 'R231', '2012–2020', 'Roadster', 'Mercedes-Benz SL belongs to the R231 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz SL относится к серии R231. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz SL R231 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000087', 'sl-r232', 'Mercedes-AMG SL', 'Roadster/Convertible', 'SL', 'R232', '2022–present', 'Roadster', 'Mercedes-AMG SL belongs to the R232 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-AMG SL относится к серии R232. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-AMG SL R232 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000088', 's-class-cabriolet-a217', 'Mercedes-Benz S-Class Cabriolet', 'Roadster/Convertible', 'S-Class', 'A217', '2015–2020', 'Cabriolet', 'Mercedes-Benz S-Class Cabriolet belongs to the A217 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz S-Class Cabriolet относится к серии A217. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz S-Class Cabriolet A217 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000089', 'e-class-cabriolet-a238', 'Mercedes-Benz E-Class Cabriolet', 'Roadster/Convertible', 'E-Class', 'A238', '2017–2023', 'Cabriolet', 'Mercedes-Benz E-Class Cabriolet belongs to the A238 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz E-Class Cabriolet относится к серии A238. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz E-Class Cabriolet A238 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000090', 'classic-300sl-w198', 'Mercedes-Benz 300 SL Gullwing', 'Classic', 'Classic', 'W198', '1954–1957', 'Sports coupé', 'Mercedes-Benz 300 SL Gullwing belongs to the W198 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz 300 SL Gullwing относится к серии W198. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz 300 SL Gullwing W198 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000091', 'classic-300sl-roadster-w198', 'Mercedes-Benz 300 SL Roadster', 'Classic', 'Classic', 'W198', '1957–1963', 'Roadster', 'Mercedes-Benz 300 SL Roadster belongs to the W198 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz 300 SL Roadster относится к серии W198. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz 300 SL Roadster W198 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000092', 'classic-190sl-w121', 'Mercedes-Benz 190 SL', 'Classic', 'Classic', 'W121', '1955–1963', 'Roadster', 'Mercedes-Benz 190 SL belongs to the W121 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz 190 SL относится к серии W121. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz 190 SL W121 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000093', 'classic-600-w100', 'Mercedes-Benz 600', 'Classic', 'Classic', 'W100', '1963–1981', 'Luxury saloon', 'Mercedes-Benz 600 belongs to the W100 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz 600 относится к серии W100. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz 600 W100 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE),
('50000000-0000-0000-0000-000000000094', 'classic-pagoda-w113', 'Mercedes-Benz 280 SL Pagoda', 'Classic', 'Classic', 'W113', '1963–1971', 'Roadster', 'Mercedes-Benz 280 SL Pagoda belongs to the W113 model series. This generation-specific entry contains verified identity information and does not infer equipment or performance data.', 'Mercedes-Benz 280 SL Pagoda относится к серии W113. Карточка содержит сведения о поколении и не приписывает автомобилю неподтверждённые характеристики.', 'Mercedes-Benz 280 SL Pagoda W113 моделдер сериясына кирет. Карточка муун тууралуу так маалымат берет жана тастыкталбаган мүнөздөмөлөрдү кошпойт.', NULL, NULL, NULL, FALSE, TRUE);


-- Source migration: V7__verified_rental_fleet.sql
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


-- Source migration: V8__listing_details_and_photos.sql
ALTER TABLE marketplace_listings
    ADD COLUMN engine_cc INTEGER CHECK (engine_cc >= 0),
    ADD COLUMN fuel_type VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN transmission VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN drivetrain VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN vehicle_condition VARCHAR(30) NOT NULL DEFAULT 'UNKNOWN',
    ADD COLUMN updated_at TIMESTAMPTZ;
UPDATE marketplace_listings SET updated_at = created_at;
ALTER TABLE marketplace_listings ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE marketplace_listings DROP CONSTRAINT marketplace_listings_status_check;
ALTER TABLE marketplace_listings ADD CONSTRAINT marketplace_listings_status_check
    CHECK (status IN ('PENDING', 'VERIFIED', 'REJECTED', 'SOLD', 'ARCHIVED'));

CREATE TABLE listing_photos (
    id UUID PRIMARY KEY,
    listing_id UUID NOT NULL REFERENCES marketplace_listings(id) ON DELETE CASCADE,
    content_type VARCHAR(40) NOT NULL,
    image_data BYTEA NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX listing_photos_listing_idx ON listing_photos(listing_id, created_at);


-- Source migration: V9__rental_delivery_and_reviews.sql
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


-- Source migration: V10__rental_translations.sql
ALTER TABLE rental_vehicles ADD COLUMN edition_note_ru TEXT, ADD COLUMN edition_note_ky TEXT,
    ADD COLUMN specifications_ru TEXT, ADD COLUMN specifications_ky TEXT,
    ADD COLUMN conditions_ru TEXT, ADD COLUMN conditions_ky TEXT,
    ADD COLUMN contact_ru TEXT, ADD COLUMN contact_ky TEXT;
UPDATE rental_vehicles SET
    edition_note_ru = CASE generation WHEN 'W222' THEN 'Чёрный Mercedes-AMG S 63 поколения W222 (2013–2020).' WHEN 'W463A' THEN 'Чёрный Mercedes-AMG G 63 поколения W463A (2018–2024).' ELSE 'Независимая роскошная переделка в стиле Maybach.' END,
    edition_note_ky = CASE generation WHEN 'W222' THEN 'W222 муунундагы кара Mercedes-AMG S 63 (2013–2020).' WHEN 'W463A' THEN 'W463A муунундагы кара Mercedes-AMG G 63 (2018–2024).' ELSE 'Maybach стилиндеги өзүнчө жасалган люкс өзгөртүү.' END,
    specifications_ru = CASE generation WHEN 'W222' THEN 'W222 · роскошный седан · чёрный цвет' WHEN 'W463A' THEN 'W463A · внедорожник · чёрный цвет' ELSE 'W447 · пассажирский фургон · индивидуальный салон в стиле Maybach' END,
    specifications_ky = CASE generation WHEN 'W222' THEN 'W222 · люкс седан · кара түс' WHEN 'W463A' THEN 'W463A · жол тандабас · кара түс' ELSE 'W447 · жүргүнчү фургону · Maybach стилиндеги жеке салон' END,
    conditions_ru = 'Нужны действующие водительские права и удостоверение личности. Топливо и залог согласуются до подтверждения. Бронирование зависит от наличия.',
    conditions_ky = 'Жарактуу айдоочулук күбөлүк жана өздүк документ керек. Күйүүчү май жана күрөө ырастоого чейин макулдашылат. Брондоо бош орунга жараша болот.',
    contact_ru = 'Пункт аренды в Бишкеке · Отправьте заявку на этой странице',
    contact_ky = 'Бишкектеги ижара бөлүмү · Бул барактан өтүнүч жөнөтүңүз'
WHERE active = TRUE;


-- Source migration: V11__seller_profiles.sql
CREATE TABLE seller_profiles (
    user_id UUID PRIMARY KEY REFERENCES user_accounts(id),
    city VARCHAR(80) NOT NULL,
    biography VARCHAR(1000) NOT NULL,
    public_contact VARCHAR(200),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);


-- Source migration: V12__rental_photo_attribution.sql
ALTER TABLE rental_vehicles ADD COLUMN image_credit VARCHAR(300), ADD COLUMN image_source_url VARCHAR(700);
UPDATE rental_vehicles r SET image_credit = m.image_credit, image_source_url = m.image_source_url
FROM vehicle_models m WHERE r.image_url = m.image_url AND r.image_url IS NOT NULL;


-- Source migration: V13__record_timestamps.sql
ALTER TABLE vehicle_models ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE user_accounts ADD COLUMN updated_at TIMESTAMPTZ;
UPDATE user_accounts SET updated_at = created_at;
ALTER TABLE user_accounts ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE rental_bookings ADD COLUMN updated_at TIMESTAMPTZ;
UPDATE rental_bookings SET updated_at = created_at;
ALTER TABLE rental_bookings ALTER COLUMN updated_at SET NOT NULL;


-- Source migration: V14__car_sharing.sql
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


-- Source migration: V15__sharing_self_drive_option.sql
ALTER TABLE sharing_vehicles ADD COLUMN without_driver BOOLEAN NOT NULL DEFAULT TRUE;


-- Source migration: V16__add_marketplace_body_type.sql
ALTER TABLE marketplace_listings
    ADD COLUMN body_type VARCHAR(40) NOT NULL DEFAULT 'UNKNOWN'
        CHECK (body_type IN ('SEDAN', 'SUV', 'COUPE', 'CONVERTIBLE', 'WAGON', 'VAN', 'OTHER', 'UNKNOWN'));

CREATE INDEX marketplace_listings_specs_idx
    ON marketplace_listings (fuel_type, transmission, drivetrain, body_type);

