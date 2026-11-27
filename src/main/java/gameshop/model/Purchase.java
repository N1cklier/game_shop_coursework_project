package gameshop.model;

/**
 * Модель покупки в игровом магазине.
 * Содержит сведения о совершённой операции:
 * идентификаторы игрока и предмета, название предмета,
 * стоимость и дату совершения покупки.
 */
public record Purchase(
        int purchaseId,
        int playerId,
        int itemId,
        String itemName,
        int price,
        String purchaseDate
) {}
