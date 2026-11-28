package gameshop.exception;

/**
 * Пользовательское исключение игрового магазина.
 * Используется для обработки ошибок бизнес-логики.
 * Содержит код ошибки, текстовое описание и HTTP-статус,
 * которые могут быть переданы клиенту через REST API.
 */
public class ShopException extends RuntimeException {

    // Уникальный код ошибки для идентификации её типа.
    private final String code;

    // HTTP-статус, соответствующий возникшей ошибке.
    private final int status;

    public ShopException(String code, String message, int status) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public int getStatus() {
        return status;
    }

    public static ShopException playerNotFound(int id) {
        return new ShopException(
                "PLAYER_NOT_FOUND",
                "Игрок с ID " + id + " не найден",
                404
        );
    }

    public static ShopException itemNotFound(int id) {
        return new ShopException(
                "ITEM_NOT_FOUND",
                "Предмет с ID " + id + " не найден",
                404
        );
    }

    public static ShopException insufficientFunds() {
        return new ShopException(
                "INSUFFICIENT_FUNDS",
                "Недостаточно средств для покупки",
                409
        );
    }
}
