-- Включение проверки внешних ключей SQLite.
PRAGMA foreign_keys = ON;

-- Таблица игроков.
-- Хранит идентификаторы, имена и баланс игровой валюты.
CREATE TABLE IF NOT EXISTS PLAYER (
    player_id INTEGER PRIMARY KEY AUTOINCREMENT,
    nickname VARCHAR(50) NOT NULL,
    balance INTEGER NOT NULL CHECK (balance >= 0)
);

-- Таблица предметов игрового магазина.
-- Содержит каталог доступных для покупки предметов.
CREATE TABLE IF NOT EXISTS ITEM (
    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(100) NOT NULL,
    price INTEGER NOT NULL CHECK (price >= 0),
    description VARCHAR(255)
);

-- Таблица истории покупок.
-- Каждая запись соответствует отдельной совершённой покупке.
CREATE TABLE IF NOT EXISTS PURCHASE (
    purchase_id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id INTEGER NOT NULL,
    item_id INTEGER NOT NULL,
    price INTEGER NOT NULL CHECK (price >= 0),
    purchase_date TEXT NOT NULL,
    FOREIGN KEY (player_id) REFERENCES PLAYER(player_id),
    FOREIGN KEY (item_id) REFERENCES ITEM(item_id)
);

-- Таблица инвентаря игроков.
-- Хранит приобретённые предметы и их количество.
CREATE TABLE IF NOT EXISTS INVENTORY (
    player_id INTEGER NOT NULL,
    item_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (player_id, item_id),
    FOREIGN KEY (player_id) REFERENCES PLAYER(player_id),
    FOREIGN KEY (item_id) REFERENCES ITEM(item_id)
);
