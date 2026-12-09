INSERT INTO service_catalog (id, code, name, description, active, created_at) VALUES
    (1, 'SMS', 'SMS-пакет', 'Пакет исходящих SMS', 1, CURRENT_TIMESTAMP),
    (2, 'CALL', 'Голосовые звонки', 'Пакет минут на звонки', 1, CURRENT_TIMESTAMP),
    (3, 'DATA', 'Мобильный интернет', 'Пакет трафика', 1, CURRENT_TIMESTAMP),
    (4, 'ROAMING', 'Роуминг', 'Услуги в роуминге', 1, CURRENT_TIMESTAMP),
    (5, 'VOICEMAIL', 'Голосовая почта', 'Автоответчик', 1, CURRENT_TIMESTAMP),
    (6, 'CALLER_ID', 'Определитель номера', 'Показ номера звонящего', 1, CURRENT_TIMESTAMP);
