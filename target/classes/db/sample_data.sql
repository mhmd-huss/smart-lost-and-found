
USE smart_lost_found;

INSERT INTO categories (name, description)
VALUES
    ('Electronics', 'Phones, laptops, headphones, chargers and other electronic devices'),

    ('Personal Belongings', 'Wallets, bags, clothing, bottles and personal items'),

    ('Documents & Accessories', 'Student IDs, passports, notebooks, keys and similar items')

ON DUPLICATE KEY UPDATE
    description = VALUES(description);
