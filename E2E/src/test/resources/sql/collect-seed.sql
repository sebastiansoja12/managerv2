INSERT INTO suppliers (supplier_id, supplier_code, department_id, first_name, last_name, status, city, country,
                       created_user_id, created_at, tenant_id)
VALUES (930001, 'e2eCollect', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1001, now(), 1);

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
VALUES (900000101, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0101', 'E2E-COLLECT-0101', 1, 'NOT_REQUIRED'),
       (900000102, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'PREPARED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0102', 'E2E-COLLECT-0102', 1, 'NOT_REQUIRED'),
       (900000103, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0103', 'E2E-COLLECT-0103', 1, 'NOT_REQUIRED'),
       (900000104, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'SENT', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0104', 'E2E-COLLECT-0104', 1, 'NOT_REQUIRED');

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      origin_department_id, destination_department_id, current_department_id,
                      current_department_since, delivery_method, supplier_id, signature_required, tenant_id)
VALUES ('e2e-collect-0101', 900000101, 'SHIPMENT', '900000101', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', NULL, false, 1),
       ('e2e-collect-0102', 900000102, 'SHIPMENT', '900000102', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', NULL, false, 1),
       ('e2e-collect-0103', 900000103, 'SHIPMENT', '900000103', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', NULL, false, 1);

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, comment)
SELECT gen_random_uuid(), id, 1, now(), 'IN_PROGRESS', 'DEPOT', 'Shipment created'
FROM delivery
WHERE id LIKE 'e2e-collect-01%';
