WITH seed(id, user_id, service_id, active, assigned_at) AS (
    VALUES
        (1, 1, 1, 1, datetime('now', '-30 days')),
        (2, 1, 2, 1, datetime('now', '-29 days')),
        (3, 1, 3, 1, datetime('now', '-28 days')),
        (4, 2, 1, 1, datetime('now', '-27 days')),
        (5, 2, 3, 1, datetime('now', '-26 days')),
        (6, 2, 4, 0, datetime('now', '-25 days')),
        (7, 3, 2, 1, datetime('now', '-24 days')),
        (8, 3, 5, 1, datetime('now', '-23 days')),
        (9, 3, 4, 1, datetime('now', '-22 days')),
        (10, 4, 1, 1, datetime('now', '-21 days')),
        (11, 4, 3, 1, datetime('now', '-20 days')),
        (12, 5, 2, 1, datetime('now', '-19 days')),
        (13, 6, 3, 1, datetime('now', '-18 days')),
        (14, 6, 4, 1, datetime('now', '-17 days')),
        (15, 7, 5, 1, datetime('now', '-16 days')),
        (16, 8, 1, 1, datetime('now', '-15 days')),
        (17, 8, 2, 0, datetime('now', '-14 days')),
        (18, 9, 6, 1, datetime('now', '-13 days')),
        (19, 10, 1, 1, datetime('now', '-12 days')),
        (20, 10, 2, 1, datetime('now', '-11 days')),
        (21, 11, 3, 1, datetime('now', '-10 days')),
        (22, 13, 6, 1, datetime('now', '-9 days')),
        (23, 14, 5, 1, datetime('now', '-8 days')),
        (24, 14, 4, 1, datetime('now', '-7 days'))
)
INSERT INTO user_services (id, user_id, service_id, active, assigned_at, removed_at)
SELECT id, user_id, service_id, active, assigned_at,
       CASE WHEN active = 0 THEN datetime(assigned_at, '+10 days') END
FROM seed;
