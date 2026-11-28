package gameshop.dto;

/**
 * DTO ответа на запрос покупки предмета.
 * Содержит информацию о результате операции:
 * сообщение об успешной покупке, идентификаторы игрока
 * и предмета, название предмета, списанную стоимость
 * и оставшийся баланс игрока.
 */
public record PurchaseResponse(
        String message,
        int playerId,
        int itemId,
        String itemName,
        int charged,
        int balance
) {}
