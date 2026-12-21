INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, shipment_related_id, created_at, updated_at, locked,
                      shipment_priority, service_level, signature_required, price_amount, price_currency, length, width,
                      height, length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id,
                      payment_state)
VALUES (900000202, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'UNDELIVERABLE', 'CHILD', 900000212, now() - interval '1 day', now(), false, 'MEDIUM',
        'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG',
        '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0202', 'E2E-RETURN-0202', 1, 'NOT_REQUIRED');

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      origin_department_id, destination_department_id, signature_required, operator_id)
VALUES ('e2e-return-delivery-0202', 900000202, 'SHIPMENT', '900000202', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, false, 1);

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, comment)
VALUES ('6f1c5e2a-0e7b-4c39-9a51-0d6f4f0e2202', 'e2e-return-delivery-0202', 1, now(), 'IN_PROGRESS', 'DEPOT',
        'Shipment created');

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, shipment_related_id, created_at, updated_at, locked,
                      shipment_priority, service_level, signature_required, price_amount, price_currency, length, width,
                      height, length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id,
                      payment_state)
VALUES (900000201, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'UNDELIVERABLE', 'CHILD', 900000211, now() - interval '1 day', now(), false, 'MEDIUM',
        'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG',
        '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0201', 'E2E-RETURN-0201', 1, 'NOT_REQUIRED');

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      origin_department_id, destination_department_id, signature_required, operator_id)
VALUES ('e2e-return-delivery-0201', 900000201, 'SHIPMENT', '900000201', 'OUTBOUND', now(), 0, 'CREATED', 1, 1, false, 1);

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, comment)
VALUES ('6f1c5e2a-0e7b-4c39-9a51-0d6f4f0e2201', 'e2e-return-delivery-0201', 1, now(), 'IN_PROGRESS', 'DEPOT',
        'Shipment created');

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, shipment_related_id, created_at, updated_at, locked,
                      shipment_priority, service_level, signature_required, price_amount, price_currency, length, width,
                      height, length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id,
                      payment_state)
VALUES (900000211, 'Anna', 'Odbiorca', '+48444555666', 'odbiorca@manager.local', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'Jan', 'Nadawca', 'nadawca@manager.local', '+48111222333', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'PLANNED', 'PARENT', NULL, now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000,
        10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0211', 'E2E-RETURN-0211', 1, 'NOT_REQUIRED');

INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, shipment_related_id, created_at, updated_at, locked,
                      shipment_priority, service_level, signature_required, price_amount, price_currency, length, width,
                      height, length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id,
                      payment_state)
VALUES (900000212, 'Anna', 'Odbiorca', '+48444555666', 'odbiorca@manager.local', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'Jan', 'Nadawca', 'nadawca@manager.local', '+48111222333', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'PLANNED', 'PARENT', NULL, now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000,
        10.000, 'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0212', 'E2E-RETURN-0212', 1, 'NOT_REQUIRED');
