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
