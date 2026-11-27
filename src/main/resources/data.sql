-- Добавление тестового игрока.
-- Игрок создаётся только в том случае, если запись
-- с идентификатором 1 ещё отсутствует.
INSERT INTO PLAYER(player_id, nickname, balance)
SELECT 1, 'PlayerOne', 1000
WHERE NOT EXISTS (
    SELECT 1
    FROM PLAYER
    WHERE player_id = 1
);

-- Добавление предметов игрового магазина.

INSERT INTO ITEM(item_id, name, price, description)
SELECT 1, 'Зелье здоровья', 150,
       'Восстанавливает часть здоровья персонажа'
WHERE NOT EXISTS (
    SELECT 1
    FROM ITEM
    WHERE item_id = 1
);

INSERT INTO ITEM(item_id, name, price, description)
SELECT 2, 'Кристалл опыта', 300,
       'Используется как фокусировка для заклинаний'
WHERE NOT EXISTS (
    SELECT 1
    FROM ITEM
    WHERE item_id = 2
);

INSERT INTO ITEM(item_id, name, price, description)
SELECT 3, 'Сундук с ресурсами', 500,
       'Открой и получи большой лут!'
WHERE NOT EXISTS (
    SELECT 1
    FROM ITEM
    WHERE item_id = 3
);
