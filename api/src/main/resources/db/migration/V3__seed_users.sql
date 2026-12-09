WITH seed(id, username, status) AS (
    VALUES
        (1, 'alice', 'ACTIVE'),
        (2, 'bob', 'ACTIVE'),
        (3, 'charlie', 'ACTIVE'),
        (4, 'dave', 'BLOCKED'),
        (5, 'eve', 'ACTIVE'),
        (6, 'frank', 'ACTIVE'),
        (7, 'grace', 'ACTIVE'),
        (8, 'henry', 'BLOCKED'),
        (9, 'irene', 'ACTIVE'),
        (10, 'jack', 'ACTIVE'),
        (11, 'kate', 'ACTIVE'),
        (12, 'leo', 'BLOCKED'),
        (13, 'mona', 'ACTIVE'),
        (14, 'nick', 'ACTIVE'),
        (15, 'olga', 'BLOCKED')
)
INSERT INTO users (id, username, email, password_hash, status, created_at, updated_at)
SELECT id, username, username || '@example.com', '$2a$10$GRLdNijSQMUvl/au9ofL.eDwmoohzzS7.rmNSJZ.0FxO/BTk76klW',
       status, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM seed;
