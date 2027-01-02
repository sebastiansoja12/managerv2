INSERT INTO shipment (shipment_id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit, external_id, tracking_number, tenant_id, payment_state)
SELECT seeded.id, first_name, last_name, sender_telephone, sender_email, sender_city, sender_street,
                      sender_postal_code, sender_country_code, recipient_first_name, recipient_last_name,
                      recipient_email, recipient_telephone, recipient_city, recipient_street, recipient_postal_code,
                      recipient_country_code, status, type, created_at, updated_at, locked, shipment_priority,
                      service_level, signature_required, price_amount, price_currency, length, width, height,
                      length_unit, weight_value, weight_unit,
       CAST(gen_random_uuid() AS VARCHAR), 'E2E-WORK-' || seeded.id, tenant_id, payment_state
FROM shipment
         JOIN (VALUES (940001, 2301), (940002, 2301), (940003, 2302)) AS seeded(id, source_id)
              ON shipment.shipment_id = seeded.source_id;

UPDATE shipment
SET shipment_related_id = shipment_id
WHERE shipment_id = 940001;

INSERT INTO deliveries (id, target_type, target_id, status, origin_department_id, origin_method,
                        destination_department_id, destination_method, current_department_since, supplier_id,
                        signature_required, created_at, version, tenant_id)
VALUES ('e2e-work-waiting', 'SHIPMENT', '940001', 'IN_PROGRESS', 2001, 'DEPARTMENT', 2001, 'COURIER', now(), NULL, false,
        now() - interval '1 day', 0, 2001),
       ('e2e-work-failed', 'SHIPMENT', '940002', 'IN_PROGRESS', 2001, 'DEPARTMENT', 2001, 'COURIER', now(), 940030, false,
        now() - interval '1 day', 0, 2001),
       ('e2e-work-other-tenant', 'SHIPMENT', '940003', 'IN_PROGRESS', 2001, 'DEPARTMENT', 2001, 'COURIER', now(), 940030,
        false, now() - interval '1 day', 0, 2002);

INSERT INTO delivery_steps (id, delivery_id, step_number, status, attempt_result, location_type,
                            current_department_id, occurred_at, supplier_id)
VALUES (gen_random_uuid(), 'e2e-work-waiting', 1, 'ACCEPTED', NULL, 'DEPARTMENT', 2001, now() - interval '1 hour', NULL),
       (gen_random_uuid(), 'e2e-work-failed', 1, 'ACCEPTED', NULL, 'DEPARTMENT', 2001, now() - interval '1 hour', NULL),
       (gen_random_uuid(), 'e2e-work-failed', 2, 'ATTEMPT_FAILED', 'RECIPIENT_UNAVAILABLE', 'RECIPIENT', 2001, now(),
        940030),
       (gen_random_uuid(), 'e2e-work-other-tenant', 1, 'ACCEPTED', NULL, 'DEPARTMENT', 2001, now() - interval '1 hour',
        NULL);

INSERT INTO deliveries_rd (id, target_type, target_id, status, last_step_status, attempt_result, origin_department_id,
                           destination_department_id, current_department_id, destination_method, step_count, created_at,
                           supplier_id, last_event_at, tenant_id)
SELECT d.id, d.target_type, d.target_id, d.status, step.status, step.attempt_result, d.origin_department_id,
       d.destination_department_id, step.current_department_id, d.destination_method, step.step_number, d.created_at,
       d.supplier_id, now(), d.tenant_id
FROM deliveries d
         JOIN delivery_steps step ON step.delivery_id = d.id
WHERE d.id LIKE 'e2e-work-%'
  AND step.step_number = (SELECT MAX(last_step.step_number) FROM delivery_steps last_step WHERE last_step.delivery_id = d.id);
