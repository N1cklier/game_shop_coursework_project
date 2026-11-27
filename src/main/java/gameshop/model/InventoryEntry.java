package gameshop.model;

/**
 * Модель записи инвентаря игрока.
 * Содержит идентификаторы игрока и предмета,
 * название предмета и его количество.
 */
public record InventoryEntry(
        int playerId,
        int itemId,
        String itemName,
        int quantity
) {}
