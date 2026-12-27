INSERT INTO users (user_id, username, password, first_name, last_name, email, role, department_id, deleted,
                   created_at, updated_at, language, initial, tenant_id)
VALUES (1071, 'e2e.courier.0071@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0071@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1072, 'e2e.courier.0072@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0072@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1073, 'e2e.courier.0073@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Kurier', 'E2E', 'e2e.courier.0073@manager.local', 'SUPPLIER', 1, false, now(), now(), 'pl', false, 1),
       (1074, 'e2e.warehouse.0074@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Magazyn', 'E2E', 'e2e.warehouse.0074@manager.local', 'WAREHOUSE', 1, false, now(), now(), 'pl', false, 1);

INSERT INTO terminals (device_id, external_device_id, device_type, status, created_at, updated_at, user_id,
                       department_code, version, last_update, active, tenant_id)
VALUES ('TL:e2e-courier-0071', 'E2E-COURIER-0071', 'TERMINAL', 'ACTIVE', now(), now(), 1071, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0072', 'E2E-COURIER-0072', 'TERMINAL', 'ACTIVE', now(), now(), 1072, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-courier-0073', 'E2E-COURIER-0073', 'TERMINAL', 'ACTIVE', now(), now(), 1073, 'KT1', '1.0.0',
        now(), true, 1),
       ('TL:e2e-warehouse-0074', 'E2E-WAREHOUSE-0074', 'TERMINAL', 'ACTIVE', now(), now(), 1074, 'KT1', '1.0.0',
        now(), true, 1);

INSERT INTO device_pair (device_pair_id, device_id, paired, pair_time, pair_key, pair_key_expires_at)
VALUES (900071, 'TL:e2e-courier-0071', true, now(),
        encode(sha256(convert_to('e2e-courier-0071-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900072, 'TL:e2e-courier-0072', true, now(),
        encode(sha256(convert_to('e2e-courier-0072-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900073, 'TL:e2e-courier-0073', true, now(),
        encode(sha256(convert_to('e2e-courier-0073-pair-key', 'UTF8')), 'hex'), now() + interval '2 days'),
       (900074, 'TL:e2e-warehouse-0074', true, now(),
        encode(sha256(convert_to('e2e-warehouse-0074-pair-key', 'UTF8')), 'hex'), now() + interval '2 days');

INSERT INTO suppliers (supplier_id, supplier_code, department_id, first_name, last_name, status, city, country,
                       created_user_id, created_at, tenant_id)
VALUES (930071, 'e2eCollectA', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1071, now(), 1),
       (930072, 'e2eCollectB', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1072, now(), 1),
       (930073, 'e2eCollectC', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', 1073, now(), 1);

INSERT INTO supplier_configurations (supplier_id, max_delivery_attempts, preferred_label_format,
                                     default_shipment_sort_order, created_at, tenant_id)
VALUES (930071, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930072, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1),
       (930073, 3, 'PDF_A6', 'DELIVERY_ORDER', now(), 1);

INSERT INTO supplier_configuration_settings (supplier_id, setting, enabled)
VALUES (930073, 'ALLOW_COLLECTION_BY_ANOTHER_COURIER', true);

UPDATE tenant_configurations
SET allow_collect_another_courier_shipment = true
WHERE tenant_id = 1;

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
VALUES (900000701, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0701', 'E2E-COLLECT-OTHER-0701', 1, 'NOT_REQUIRED'),
       (900000702, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0702', 'E2E-COLLECT-OTHER-0702', 1, 'NOT_REQUIRED'),
       (900000703, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0703', 'E2E-COLLECT-OTHER-0703', 1, 'NOT_REQUIRED'),
       (900000704, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'CREATED', 'PARENT', '2026-01-01 10:00:00', '2026-01-01 10:00:00', false, 'MEDIUM', 'STANDARD', false, 25.00,
        'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0704', 'E2E-COLLECT-OTHER-0704', 1, 'NOT_REQUIRED');

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      origin_department_id, destination_department_id, current_department_id,
                      current_department_since, delivery_method, supplier_id, signature_required, tenant_id)
VALUES ('e2e-collect-other-0701', 900000701, 'SHIPMENT', '900000701', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', 930073, false, 1),
       ('e2e-collect-other-0702', 900000702, 'SHIPMENT', '900000702', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', 930072, false, 1),
       ('e2e-collect-other-0703', 900000703, 'SHIPMENT', '900000703', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', NULL, false, 1),
       ('e2e-collect-other-0704', 900000704, 'SHIPMENT', '900000704', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, 1,
        now(), 'COURIER', 930073, false, 1);

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, comment)
SELECT gen_random_uuid(), id, 1, now(), 'IN_PROGRESS', 'DEPOT', 'Shipment created'
FROM delivery
WHERE id LIKE 'e2e-collect-other-%';
