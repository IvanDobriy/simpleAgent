INSERT INTO user_audit_log (user_id, action, timestamp, details)
SELECT id, 'REGISTER', created_at, NULL FROM users;
INSERT INTO user_audit_log (user_id, action, timestamp, details)
SELECT id, 'BLOCK', updated_at, NULL FROM users WHERE status = 'BLOCKED';
INSERT INTO user_audit_log (user_id, action, timestamp, details)
SELECT us.user_id, 'SERVICE_ADDED', us.assigned_at, s.code
FROM user_services us JOIN service_catalog s ON s.id = us.service_id;
INSERT INTO user_audit_log (user_id, action, timestamp, details)
SELECT us.user_id, 'SERVICE_REMOVED', us.removed_at, s.code
FROM user_services us JOIN service_catalog s ON s.id = us.service_id WHERE us.active = 0;
