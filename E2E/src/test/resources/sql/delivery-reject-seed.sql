INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
VALUES (900000001, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
        'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2', '40-002', 'PL',
        'SENT', 'PARENT', now(), now(), false, 'MEDIUM', 'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000,
        'CM', 2.500, 'KG', '3b0f6d1e-6a2c-4f8e-9d5b-2e7a1c9f0001', 'E2E-REJECT-0001', 1, 'NOT_REQUIRED');

INSERT INTO deliveries (id, target_type, target_id, status, origin_department_id, origin_method,
                        destination_department_id, destination_method, current_department_since, supplier_id,
                        signature_required, created_at, version, tenant_id)
VALUES ('e2e-reject-delivery-0001', 'SHIPMENT', '900000001', 'CREATED', 1, 'DEPARTMENT', 1, 'COURIER', now(), NULL, false, now(), 0, 1);

INSERT INTO delivery_steps (id, delivery_id, step_number, status, location_type, current_department_id, occurred_at)
SELECT gen_random_uuid(), id, 1, 'CREATED', 'DEPARTMENT', origin_department_id, created_at
FROM deliveries
WHERE id LIKE 'e2e-reject-delivery-%';

INSERT INTO suppliers (supplier_id, supplier_code, department_id, first_name, last_name, status, city, country,
                       created_at, tenant_id)
VALUES (930051, 'e2eSupplier', 1, 'Kurier', 'E2E', 'ACTIVE', 'Katowice', 'PL', now(), 1);
