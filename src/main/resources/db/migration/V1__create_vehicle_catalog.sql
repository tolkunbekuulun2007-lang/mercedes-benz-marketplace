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
