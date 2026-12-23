INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, operator_id, payment_state)
SELECT seeded.id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit,
       CAST(gen_random_uuid() AS VARCHAR), 'E2E-WORK-' || seeded.id, operator_id, payment_state
FROM shipment
         JOIN (VALUES (940001, 2301), (940002, 2301), (940003, 2302)) AS seeded(id, source_id)
              ON shipment.shipment_id = seeded.source_id;

UPDATE shipment
SET shipment_related_id = shipment_id
WHERE shipment_id = 940001;

INSERT INTO delivery (id, shipment_id, target_type, target_id, delivery_type, created, delivery_status, status,
                      origin_department_id, destination_department_id, current_department_id,
                      current_department_since, delivery_method, supplier_id, signature_required, operator_id)
VALUES ('e2e-work-waiting', 940001, 'SHIPMENT', '940001', 'OUTBOUND', now() - interval '1 day', 0, 'MODIFIED', 2001, 2001, 2001,
        now(), 'COURIER', NULL, false, 2001),
       ('e2e-work-failed', 940002, 'SHIPMENT', '940002', 'OUTBOUND', now() - interval '1 day', 0, 'MODIFIED', 2001, 2001, 2001,
        now(), 'COURIER', 940030, false, 2001),
       ('e2e-work-other-operator', 940003, 'SHIPMENT', '940003', 'OUTBOUND', now() - interval '1 day', 0, 'MODIFIED', 2001,
        2001, 2001, now(), 'COURIER', 940030, false, 2002);

INSERT INTO delivery_step (id, delivery_id, step_number, attempted_at, outcome, delivery_status, department_id)
VALUES (gen_random_uuid(), 'e2e-work-waiting', 1, now(), 'IN_PROGRESS', 'DEPOT', 2001),
       (gen_random_uuid(), 'e2e-work-failed', 1, now(), 'IN_PROGRESS', 'DEPOT', 2001),
       (gen_random_uuid(), 'e2e-work-failed', 2, now(), 'FAILED', 'UNAVAILABLE', 2001);

INSERT INTO delivery_rd (id, shipment_id, target_type, target_id, delivery_type, delivery_status, status, origin_department_id,
                         destination_department_id, current_department_id, delivery_method, step_count, created,
                         operator_id, supplier_id, last_step_status, last_step_outcome)
SELECT d.id, d.shipment_id, d.target_type, d.target_id, d.delivery_type, 'DEPOT', d.status, d.origin_department_id,
       d.destination_department_id, d.current_department_id, d.delivery_method, 1, d.created, d.operator_id,
       d.supplier_id, CASE WHEN d.id = 'e2e-work-failed' THEN 'UNAVAILABLE' ELSE 'DEPOT' END,
       CASE WHEN d.id = 'e2e-work-failed' THEN 'FAILED' ELSE 'IN_PROGRESS' END
FROM delivery d
WHERE d.id LIKE 'e2e-work-%';
