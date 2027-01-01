INSERT INTO users (user_id, username, password, first_name, last_name, email, role, department_id, deleted,
                   created_at, updated_at, language, initial, tenant_id)
VALUES (1031, 'e2e.courier.0031@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0031@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1032, 'e2e.courier.0032@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0032@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1033, 'e2e.warehouse.0033@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Magazyn', 'E2E', 'e2e.warehouse.0033@manager.local', 'WAREHOUSE', 1, false, now(), now(), 'pl', false, 1);

INSERT INTO terminals (device_id, external_device_id, device_type, status, created_at, updated_at, user_id,
                       department_code, version, last_update, active, tenant_id)
VALUES ('TL:e2e-courier-0031', 'E2E-COURIER-0031', 'TERMINAL', 'ACTIVE', now(), now(), 1031, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0032', 'E2E-COURIER-0032', 'TERMINAL', 'ACTIVE', now(), now(), 1032, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-warehouse-0033', 'E2E-WAREHOUSE-0033', 'TERMINAL', 'ACTIVE', now(), now(), 1033, 'KT1', '1.0.0',
        now(), true, 1);

INSERT INTO device_pair (device_pair_id, device_id, paired, pair_time, pair_key, pair_key_expires_at)
VALUES (900031, 'TL:e2e-courier-0031', true, now(),
        encode(sha256(convert_to('e2e-courier-0031-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900032, 'TL:e2e-courier-0032', true, now(),
        encode(sha256(convert_to('e2e-courier-0032-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900033, 'TL:e2e-warehouse-0033', true, now(),
        encode(sha256(convert_to('e2e-warehouse-0033-pair-key', 'UTF8')), 'hex'), now() + interval '2 days');

INSERT INTO suppliers (supplier_id, supplier_code, department_id, first_name, last_name, status, city, country,
                       created_user_id, created_at, tenant_id)
VALUES (930031, 'e2eMissedA', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1031, now(), 1),
       (930032, 'e2eMissedB', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1032, now(), 1);

INSERT INTO supplier_configurations (supplier_id, max_delivery_attempts, preferred_label_format,
                                     default_shipment_sort_order, created_at, tenant_id)
VALUES (930031, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930032, 1, 'PDF_A6', 'DELIVERY_ORDER', now(), 1);

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
VALUES (900000203, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'SENT', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0203', 'E2E-MISSED-0203', 1, 'NOT_REQUIRED');

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      origin_department_id, destination_department_id, signature_required, tenant_id)
VALUES ('e2e-missed-delivery-0203', 900000203, 'SHIPMENT', '900000203', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, false, 1);

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, comment)
VALUES ('6f1c5e2a-0e7b-4c39-9a51-0d6f4f0e2203', 'e2e-missed-delivery-0203', 1, now(), 'IN_PROGRESS', 'DEPOT',
        'Shipment created');

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
VALUES (900000501, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0501', 'E2E-MISSED-0501', 1, 'NOT_REQUIRED'),
       (900000502, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0502', 'E2E-MISSED-0502', 1, 'NOT_REQUIRED'),
       (900000503, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'ACCEPTED', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0503', 'E2E-MISSED-0503', 1, 'NOT_REQUIRED'),
       (900000504, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'ACCEPTED', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0504', 'E2E-MISSED-0504', 1, 'NOT_REQUIRED'),
       (900000505, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0505', 'E2E-MISSED-0505', 1, 'NOT_REQUIRED'),
       (900000506, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'ACCEPTED', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0506', 'E2E-MISSED-0506', 1, 'NOT_REQUIRED'),
       (900000507, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0507', 'E2E-MISSED-0507', 1, 'NOT_REQUIRED');

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      supplier_id, origin_department_id, current_department_id, destination_department_id,
                      signature_required, tenant_id)
SELECT 'e2e-missed-delivery-' || shipment_id, shipment_id, 'SHIPMENT', shipment_id::varchar, 'OUTBOUND', now(), 0,
       'CREATED', 930031, 1, 1, 1, false, 1
FROM shipment
WHERE tracking_number LIKE 'E2E-MISSED-05%';

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, comment)
SELECT gen_random_uuid(), id, 1, now(), 'IN_PROGRESS', 'DEPOT', 'Shipment created'
FROM delivery
WHERE id LIKE 'e2e-missed-delivery-9%';

INSERT INTO delivery_missed_details (delivery_missed_detail_id, planned_delivery_date, created, address_changed,
                                     delivery_attempt_number, shipment_id, tenant_id)
VALUES (900000502, now() - interval '2 days', now() - interval '2 days', false, 1, 900000502, 1),
       (900000503, now() - interval '3 days', now() - interval '3 days', false, 1, 900000503, 1),
       (900000513, now() - interval '2 days', now() - interval '2 days', false, 2, 900000503, 1);
