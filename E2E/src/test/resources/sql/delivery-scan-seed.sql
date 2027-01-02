INSERT INTO users (user_id, username, password, first_name, last_name, email, role, department_id, deleted,
                   created_at, updated_at, language, initial, tenant_id)
VALUES (1021, 'e2e.courier.0021@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0021@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1022, 'e2e.courier.0022@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0022@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1023, 'e2e.courier.0023@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0023@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1);

INSERT INTO terminals (device_id, external_device_id, device_type, status, created_at, updated_at, user_id,
                       department_code, version, last_update, active, tenant_id)
VALUES ('TL:e2e-courier-0021', 'E2E-COURIER-0021', 'TERMINAL', 'ACTIVE', now(), now(), 1021, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0022', 'E2E-COURIER-0022', 'TERMINAL', 'ACTIVE', now(), now(), 1022, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0023', 'E2E-COURIER-0023', 'TERMINAL', 'ACTIVE', now(), now(), 1023, 'KT1', '1.0.0',
        now(), true, 1);

INSERT INTO device_pair (device_pair_id, device_id, paired, pair_time, pair_key, pair_key_expires_at)
VALUES (900021, 'TL:e2e-courier-0021', true, now(),
        encode(sha256(convert_to('e2e-courier-0021-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900022, 'TL:e2e-courier-0022', true, now(),
        encode(sha256(convert_to('e2e-courier-0022-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900023, 'TL:e2e-courier-0023', true, now(),
        encode(sha256(convert_to('e2e-courier-0023-pair-key', 'UTF8')), 'hex'), now() + interval '2 days');

INSERT INTO suppliers (supplier_id, supplier_code, department_id, first_name, last_name, status, city, country,
                       created_user_id, created_at, tenant_id)
VALUES (930021, 'e2eHandoverA', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1021, now(), 1),
       (930022, 'e2eHandoverB', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1022, now(), 1),
       (930023, 'e2eHandoverC', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1023, now(), 1);

INSERT INTO supplier_configurations (supplier_id, max_delivery_attempts, preferred_label_format,
                                     default_shipment_sort_order, created_at, tenant_id)
VALUES (930021, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930022, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930023, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1);

INSERT INTO supplier_configuration_settings (supplier_id, setting, enabled)
VALUES (930022, 'SKIP_INVALID_SHIPMENTS', true),
       (930023, 'REQUIRE_DELIVERY_SCAN', false);

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
VALUES (900000401, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0401', 'E2E-HANDOVER-0401', 1, 'NOT_REQUIRED'),
       (900000402, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0402', 'E2E-HANDOVER-0402', 1, 'NOT_REQUIRED'),
       (900000403, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0403', 'E2E-HANDOVER-0403', 1, 'NOT_REQUIRED'),
       (900000404, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0404', 'E2E-HANDOVER-0404', 1, 'NOT_REQUIRED'),
       (900000405, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0405', 'E2E-HANDOVER-0405', 1, 'NOT_REQUIRED'),
       (900000406, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0406', 'E2E-HANDOVER-0406', 1, 'NOT_REQUIRED'),
       (900000407, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0407', 'E2E-HANDOVER-0407', 1, 'NOT_REQUIRED'),
       (900000408, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'OUT_FOR_DELIVERY', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0408', 'E2E-HANDOVER-0408', 1, 'NOT_REQUIRED');

INSERT INTO deliveries (id, target_type, target_id, status, origin_department_id, origin_method,
                        destination_department_id, destination_method, current_department_since, supplier_id,
                        signature_required, created_at, version, tenant_id)
SELECT 'e2e-handover-delivery-' || shipment_id, 'SHIPMENT', shipment_id::varchar, 'CREATED', 1, 'DEPARTMENT', 1, 'COURIER', now(),
       NULL, false, now(), 0, 1
FROM shipment
WHERE tracking_number LIKE 'E2E-HANDOVER-04%';

INSERT INTO delivery_steps (id, delivery_id, step_number, status, location_type, current_department_id, occurred_at)
SELECT gen_random_uuid(), id, 1, 'CREATED', 'DEPARTMENT', origin_department_id, created_at
FROM deliveries
WHERE id LIKE 'e2e-handover-delivery-%';
