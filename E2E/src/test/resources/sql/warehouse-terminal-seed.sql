INSERT INTO users (user_id, username, password, first_name, last_name, email, role, department_id, deleted,
                   created_at, updated_at, language, initial, operator_id)
VALUES (1002, 'e2e.warehouse@manager.local', '$2a$10$GIi6ypLfEcfc.9Q9R99IAeeZn9cCL0YpG8fUEIKijN.hs4koSdE5y',
        'Magazyn', 'E2E', 'e2e.warehouse@manager.local', 'WAREHOUSE', 1, false, now(), now(), 'pl', false, 1)
ON CONFLICT DO NOTHING;

INSERT INTO terminals (device_id, external_device_id, device_type, status, created_at, updated_at, user_id,
                       department_code, version, last_update, active, operator_id)
VALUES ('TL:e2e-warehouse-0001', 'E2E-WAREHOUSE-0001', 'TERMINAL', 'ACTIVE', now(), now(), 1002, 'KT1', '1.0.0',
        now(), true, 1)
ON CONFLICT DO NOTHING;

INSERT INTO device_pair (device_pair_id, device_id, paired, pair_time, pair_key, pair_key_expires_at)
VALUES (900002, 'TL:e2e-warehouse-0001', true, now(),
        encode(sha256(convert_to('e2e-warehouse-0001-pair-key', 'UTF8')), 'hex'), now() + interval '2 days')
ON CONFLICT DO NOTHING;
