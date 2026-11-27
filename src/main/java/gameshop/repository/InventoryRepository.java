package gameshop.repository;

import gameshop.model.InventoryEntry;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с инвентарём игроков.
 * Обеспечивает получение предметов игрока
 * и изменение их количества в инвентаре.
 */
@Repository
public class InventoryRepository {

    // Объект для выполнения SQL-запросов.
    private final JdbcTemplate jdbc;

    public InventoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Получает все предметы из инвентаря игрока.
     * Дополнительно извлекает названия предметов из таблицы ITEM.
     */
    public List<InventoryEntry> findByPlayerId(int playerId) {

        return jdbc.query(
                "SELECT i.player_id, i.item_id, " +
                        "t.name, i.quantity " +
                        "FROM INVENTORY i " +
                        "JOIN ITEM t ON t.item_id = i.item_id " +
                        "WHERE i.player_id = ? " +
                        "ORDER BY t.name",

                // Преобразуем каждую строку результата в объект InventoryEntry.
                (rs, rowNum) -> new InventoryEntry(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getString(3),
                        rs.getInt(4)
                ),

                playerId
        );
    }

    /**
     * Добавляет предмет в инвентарь игрока.
     * Если такой предмет уже присутствует,
     * его количество увеличивается на одну единицу.
     */
    public void addItem(int playerId, int itemId) {

        jdbc.update(
                "INSERT INTO INVENTORY " +
                        "(player_id, item_id, quantity) " +
                        "VALUES (?, ?, 1) " +

                        // Если запись с такой комбинацией игрока
                        // и предмета уже существует, увеличиваем
                        // количество предметов на одну единицу.
                        "ON CONFLICT(player_id, item_id) " +
                        "DO UPDATE SET quantity = quantity + 1",

                playerId,
                itemId
        );
    }
}
