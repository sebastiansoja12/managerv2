INSERT INTO operators (operator_id, registering_user_id, tax_id, supports_lockers, supports_international_shipping,
                       supports_cash_on_delivery, contact_phone, contact_email, name, status, created_at, updated_at)
VALUES (2001, 2101, '2001200120', true, true, true, '+48200100100', 'operator.a@manager.local', 'E2E Operator A',
        'ACTIVE', now(), now()),
       (2002, 2201, '2002200220', true, true, true, '+48200200200', 'operator.b@manager.local', 'E2E Operator B',
        'ACTIVE', now(), now())
ON CONFLICT DO NOTHING;

INSERT INTO operator_configurations (operator_id, max_weight, min_weight, max_length, max_width, max_height,
                                     max_shipment_value, min_delivery_days, max_delivery_days, express_delivery_days,
                                     same_day_delivery_hours, international_delivery_days)
VALUES (2001, 30.0, 0.1, 200.0, 200.0, 200.0, 10000.0, 1, 3, 1, 0, 7),
       (2002, 30.0, 0.1, 200.0, 200.0, 200.0, 10000.0, 1, 3, 1, 0, 7)
ON CONFLICT DO NOTHING;

INSERT INTO operator_configuration_features (operator_id, feature)
SELECT o.operator_id, f.feature
FROM operators o
         CROSS JOIN (VALUES ('DOMESTIC_SHIPPING'), ('HOME_DELIVERY'), ('TRACKING'), ('INTERNATIONAL_SHIPPING'),
                            ('CASH_ON_DELIVERY'), ('PARCEL_LOCKERS')) AS f(feature)
WHERE o.operator_id IN (2001, 2002)
ON CONFLICT DO NOTHING;

INSERT INTO department (department_id, department_code, city, street, postal_code, tax_id, telephone_number,
                        opening_hours, active, country_code, status, email, department_type, latitude, longitude,
                        created_at, updated_at, admin_user_id, created_by, last_modified_by, operator_id)
VALUES (2001, 'E2A', 'Katowice', 'Operatora A 1', '40-001', '2001200120', '+48200100100', '08:00-16:00', true, 'PL',
        'ACTIVE', 'e2a@manager.local', 'HEADQUARTERS', 50.2649, 19.0238, now(), now(), 2101, 2101, 2101, 2001),
       (2002, 'E2B', 'Kraków', 'Operatora B 1', '30-001', '2002200220', '+48200200200', '08:00-16:00', true, 'PL',
        'ACTIVE', 'e2b@manager.local', 'HEADQUARTERS', 50.0647, 19.9450, now(), now(), 2201, 2201, 2201, 2002)
ON CONFLICT DO NOTHING;

INSERT INTO users (user_id, username, password, first_name, last_name, email, role, department_id, deleted,
                   created_at, updated_at, language, initial, operator_id)
VALUES (2101, 'e2e.a.admin@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Admin', 'OperatorA', 'e2e.a.admin@manager.local', 'ADMIN', 2001, false, now(), now(), 'pl', false, 2001),
       (2102, 'e2e.a.manager@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Manager', 'OperatorA', 'e2e.a.manager@manager.local', 'MANAGER', 2001, false, now(), now(), 'pl', false, 2001),
       (2103, 'e2e.a.supplier@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Supplier', 'OperatorA', 'e2e.a.supplier@manager.local', 'SUPPLIER', 2001, false, now(), now(), 'pl', false,
        2001),
       (2104, 'e2e.a.user@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'User', 'OperatorA', 'e2e.a.user@manager.local', 'USER', 2001, false, now(), now(), 'pl', false, 2001),
       (2201, 'e2e.b.admin@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Admin', 'OperatorB', 'e2e.b.admin@manager.local', 'ADMIN', 2002, false, now(), now(), 'pl', false, 2002),
       (2202, 'e2e.b.manager@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Manager', 'OperatorB', 'e2e.b.manager@manager.local', 'MANAGER', 2002, false, now(), now(), 'pl', false, 2002),
       (2203, 'e2e.b.supplier@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Supplier', 'OperatorB', 'e2e.b.supplier@manager.local', 'SUPPLIER', 2002, false, now(), now(), 'pl', false,
        2002),
       (2204, 'e2e.b.user@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'User', 'OperatorB', 'e2e.b.user@manager.local', 'USER', 2002, false, now(), now(), 'pl', false, 2002),
       (2205, 'e2e.b.superadmin@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq',
        'Superadmin', 'OperatorB', 'e2e.b.superadmin@manager.local', 'SUPERADMIN', 2002, false, now(), now(), 'pl',
        false, 2002)
ON CONFLICT DO NOTHING;

INSERT INTO role_permissions (id, name)
SELECT seeded.id, seeded.name
FROM (VALUES (9, 'ROLE_SUPPLIER_READ'), (10, 'ROLE_SUPPLIER_UPDATE'), (11, 'ROLE_SUPPLIER_CREATE'),
             (12, 'ROLE_SUPPLIER_DELETE')) AS seeded(id, name)
WHERE NOT EXISTS (SELECT 1 FROM role_permissions existing WHERE existing.name = seeded.name);

SELECT setval(pg_get_serial_sequence('role_permissions', 'id'), (SELECT MAX(id) FROM role_permissions));

INSERT INTO users_role_permissions (user_id, permission_id)
SELECT granted.user_id, permission.id
FROM (VALUES (2101, 'ROLE_ADMIN_'), (2201, 'ROLE_ADMIN_'), (2205, 'ROLE_ADMIN_'), (2205, 'ROLE_MANAGER_'), (2101, 'ROLE_MANAGER_'), (2201, 'ROLE_MANAGER_'),
             (2102, 'ROLE_MANAGER_'), (2202, 'ROLE_MANAGER_'), (2103, 'ROLE_SUPPLIER_'),
             (2203, 'ROLE_SUPPLIER_')) AS granted(user_id, permission_prefix)
         JOIN role_permissions permission ON permission.name LIKE granted.permission_prefix || '%'
WHERE NOT EXISTS (SELECT 1
                  FROM users_role_permissions existing
                  WHERE existing.user_id = granted.user_id
                    AND existing.permission_id = permission.id);

INSERT INTO operator_subscriptions (subscription_id, operator_id, plan, start_date, end_date, updated_by, updated_at)
VALUES ('8d1f2a40-0001-4e8a-9f21-0e2d3c4b2001', 2001, 'ENTERPRISE', current_date - 1, current_date + 365, 'e2e', now()),
       ('8d1f2a40-0002-4e8a-9f21-0e2d3c4b2002', 2002, 'ENTERPRISE', current_date - 1, current_date + 365, 'e2e', now())
ON CONFLICT DO NOTHING;

INSERT INTO platform_owners (platform_owner_id, username, password, first_name, last_name, email, deleted, created_at,
                             updated_at)
VALUES (2001, 'e2e.owner@manager.local', '$2y$10$BR2Q1zrLZka3GHcKxEv3TumUwKrt2Z5MOROGtRlhIqHEQeQxWnjFq', 'Owner',
        'E2E', 'e2e.owner@manager.local', false, now(), now())
ON CONFLICT DO NOTHING;

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id, payment_state)
VALUES (2301, 'Jan', 'NadawcaA', '+48111222333', 'nadawca.a@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'OdbiorcaA', 'odbiorca.a@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '8d1f2a40-2301-4e8a-9f21-0e2d3c4b2301', 'E2E-OPERATOR-A-2301', 2001, 'NOT_REQUIRED'),
       (2302, 'Jan', 'NadawcaB', '+48111222333', 'nadawca.b@manager.local', 'Kraków', 'Nadawcza 1', '30-001', 'PL',
        'Anna', 'OdbiorcaB', 'odbiorca.b@manager.local', '+48444555666', 'Kraków', 'Odbiorcza 2', '30-002', 'PL',
        'CREATED', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '8d1f2a40-2302-4e8a-9f21-0e2d3c4b2302', 'E2E-OPERATOR-B-2302', 2002, 'NOT_REQUIRED')
ON CONFLICT DO NOTHING;

INSERT INTO price_lists (id, operator_id, template, currency, insurance_percent, vat_percent, updated_at)
SELECT o.operator_id, o.operator_id, false, t.currency, t.insurance_percent, t.vat_percent, now()
FROM operators o
         CROSS JOIN price_lists t
WHERE t.template = true
  AND o.operator_id IN (2001, 2002)
  AND NOT EXISTS (SELECT 1 FROM price_lists existing WHERE existing.operator_id = o.operator_id);

INSERT INTO price_list_size_classes (price_list_id, position, code, max_length_cm, max_width_cm, max_height_cm, net_price)
SELECT c.id, s.position, s.code, s.max_length_cm, s.max_width_cm, s.max_height_cm, s.net_price
FROM price_lists c
         JOIN price_lists t ON t.template = true
         JOIN price_list_size_classes s ON s.price_list_id = t.id
WHERE c.operator_id IN (2001, 2002)
  AND NOT EXISTS (SELECT 1 FROM price_list_size_classes x WHERE x.price_list_id = c.id);

INSERT INTO price_list_weight_bands (price_list_id, position, from_kg, to_kg, net_surcharge)
SELECT c.id, w.position, w.from_kg, w.to_kg, w.net_surcharge
FROM price_lists c
         JOIN price_lists t ON t.template = true
         JOIN price_list_weight_bands w ON w.price_list_id = t.id
WHERE c.operator_id IN (2001, 2002)
  AND NOT EXISTS (SELECT 1 FROM price_list_weight_bands x WHERE x.price_list_id = c.id);

INSERT INTO price_list_service_levels (price_list_id, service_level, multiplier)
SELECT c.id, s.service_level, s.multiplier
FROM price_lists c
         JOIN price_lists t ON t.template = true
         JOIN price_list_service_levels s ON s.price_list_id = t.id
WHERE c.operator_id IN (2001, 2002)
  AND NOT EXISTS (SELECT 1 FROM price_list_service_levels x WHERE x.price_list_id = c.id);

INSERT INTO price_list_delivery_methods (price_list_id, delivery_method, surcharge)
SELECT c.id, d.delivery_method, d.surcharge
FROM price_lists c
         JOIN price_lists t ON t.template = true
         JOIN price_list_delivery_methods d ON d.price_list_id = t.id
WHERE c.operator_id IN (2001, 2002)
  AND NOT EXISTS (SELECT 1 FROM price_list_delivery_methods x WHERE x.price_list_id = c.id);
