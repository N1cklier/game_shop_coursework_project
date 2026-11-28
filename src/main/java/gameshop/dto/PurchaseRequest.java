package gameshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO входящего запроса на покупку предмета.
 * Содержит идентификаторы игрока и приобретаемого предмета.
 * Ограничения проверяют наличие значений
 * и то, что оба идентификатора являются положительными числами.
 */
public record PurchaseRequest(

        @NotNull
        @Min(1)
        Integer playerId,

        @NotNull
        @Min(1)
        Integer itemId

) {}
