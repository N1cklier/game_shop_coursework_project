package gameshop.model;

/**
 * Модель предмета игрового магазина.
 * Содержит идентификатор, название, стоимость
 * и текстовое описание предмета.
 */
public record Item(
        int itemId,
        String name,
        int price,
        String description
) {}
