INSERT INTO users (user_id, username, password, first_name, last_name, email, role, department_id, deleted,
                   created_at, updated_at, language, initial, operator_id)
VALUES (1011, 'e2e.courier.0011@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0011@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1012, 'e2e.courier.0012@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0012@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1013, 'e2e.courier.0013@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0013@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1);

INSERT INTO terminals (device_id, external_device_id, device_type, status, created_at, updated_at, user_id,
                       department_code, version, last_update, active, operator_id)
VALUES ('TL:e2e-courier-0011', 'E2E-COURIER-0011', 'TERMINAL', 'ACTIVE', now(), now(), 1011, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0012', 'E2E-COURIER-0012', 'TERMINAL', 'ACTIVE', now(), now(), 1012, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0013', 'E2E-COURIER-0013', 'TERMINAL', 'ACTIVE', now(), now(), 1013, 'KT1', '1.0.0',
        now(), true, 1);

INSERT INTO device_pair (device_pair_id, device_id, paired, pair_time, pair_key, pair_key_expires_at)
VALUES (900011, 'TL:e2e-courier-0011', true, now(),
        encode(sha256(convert_to('e2e-courier-0011-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900012, 'TL:e2e-courier-0012', true, now(),
        encode(sha256(convert_to('e2e-courier-0012-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900013, 'TL:e2e-courier-0013', true, now(),
        encode(sha256(convert_to('e2e-courier-0013-pair-key', 'UTF8')), 'hex'), now() + interval '2 days');

INSERT INTO suppliers (supplier_id, supplier_code, department_id, first_name, last_name, status, city, country,
                       created_user_id, created_at, operator_id)
VALUES (930011, 'e2ePickupA', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1011, now(), 1),
       (930012, 'e2ePickupB', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1012, now(), 1),
       (930013, 'e2ePickupC', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1013, now(), 1);

INSERT INTO supplier_configurations (supplier_id, max_delivery_attempts, preferred_label_format,
                                     default_shipment_sort_order, created_at, operator_id)
VALUES (930011, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930012, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930013, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1);

INSERT INTO supplier_configuration_settings (supplier_id, setting, enabled)
VALUES (930012, 'SKIP_INVALID_SHIPMENTS', true),
       (930013, 'REQUIRE_PICKUP_SCAN', false);

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id, payment_state)
VALUES (900000301, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0301', 'E2E-PICKUP-0301', 1, 'NOT_REQUIRED'),
       (900000302, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0302', 'E2E-PICKUP-0302', 1, 'NOT_REQUIRED'),
       (900000303, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0303', 'E2E-PICKUP-0303', 1, 'NOT_REQUIRED'),
       (900000304, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0304', 'E2E-PICKUP-0304', 1, 'NOT_REQUIRED'),
       (900000305, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0305', 'E2E-PICKUP-0305', 1, 'NOT_REQUIRED'),
       (900000306, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0306', 'E2E-PICKUP-0306', 1, 'NOT_REQUIRED'),
       (900000307, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0307', 'E2E-PICKUP-0307', 1, 'NOT_REQUIRED');
