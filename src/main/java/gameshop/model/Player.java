package gameshop.model;

/**
 * Модель игрока.
 * Содержит идентификатор игрока, его имя
 * и количество доступной игровой валюты.
 */
public record Player(
        int playerId,
        String nickname,
        int balance
) {}
