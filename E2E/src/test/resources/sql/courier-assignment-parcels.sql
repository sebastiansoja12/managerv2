INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, payment_state, tenant_id)
SELECT 930000 + n, 'Jan', 'Nadawca', '+48111222333', 'nadawca@manager.local', 'Katowice', 'Nadawcza 1', '40-001', 'PL',
       'Anna', 'Odbiorca', 'odbiorca@manager.local', '+48444555666', 'Katowice', 'Odbiorcza 2',
       CASE WHEN n = 3 THEN '99-999' ELSE '40-777' END, 'PL', 'SENT', 'PARENT', now(), now(), false, 'MEDIUM',
       'STANDARD', false, 25.00, 'PLN', 30.000, 20.000, 10.000, 'CM', 2.500, 'KG',
       CAST(gen_random_uuid() AS VARCHAR), 'E2E-COURIER-' || n, 'NOT_REQUIRED', 1
FROM generate_series(1, 30) AS n;

INSERT INTO deliveries (id, target_type, target_id, status, origin_department_id, origin_method,
                        destination_department_id, destination_method, current_department_since, supplier_id,
                        signature_required, created_at, version, tenant_id)
SELECT 'e2e-courier-delivery-' || n, 'SHIPMENT', CAST(930000 + n AS VARCHAR), 'IN_PROGRESS', 2, 'DEPARTMENT', 1, 'COURIER',
       now() - interval '10 minutes',
       CASE WHEN n = 5 THEN 920003 END, false, now() - interval '1 day', 0, 1
FROM generate_series(1, 30) AS n;

INSERT INTO delivery_steps (id, delivery_id, step_number, status, location_type, current_department_id, occurred_at)
SELECT gen_random_uuid(), 'e2e-courier-delivery-' || n, 1, 'ACCEPTED', 'DEPARTMENT', CASE WHEN n = 4 THEN 2 ELSE 1 END, current_department_since
FROM generate_series(1, 30) AS n
         JOIN deliveries ON deliveries.id = 'e2e-courier-delivery-' || n;
