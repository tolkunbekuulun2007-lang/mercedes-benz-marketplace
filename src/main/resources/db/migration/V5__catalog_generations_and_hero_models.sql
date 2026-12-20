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
