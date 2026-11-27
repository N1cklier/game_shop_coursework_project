package gameshop.repository;

import gameshop.model.Purchase;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Репозиторий для работы с историей покупок.
 * Обеспечивает сохранение информации о покупках
 * и получение истории операций игрока из SQLite.
 */
@Repository
public class PurchaseRepository {

    // Объект для выполнения SQL-запросов.
    private final JdbcTemplate jdbc;

    public PurchaseRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Сохраняет информацию о совершённой покупке.
     * В базу записываются идентификаторы игрока и предмета,
     * стоимость покупки и дата её совершения.
     */
    public void create(int playerId, int itemId, int price) {

        String purchaseDate = LocalDateTime.now().toString();

        jdbc.update(
                "INSERT INTO PURCHASE " +
                        "(player_id, item_id, price, purchase_date) " +
                        "VALUES (?, ?, ?, ?)",
                playerId,
                itemId,
                price,
                purchaseDate
        );
    }

    /**
     * Получает историю покупок указанного игрока.
     * Данные из PURCHASE объединяются с ITEM,
     * чтобы дополнительно получить название предмета.
     * Последние покупки отображаются первыми.
     */
    public List<Purchase> findByPlayerId(int playerId) {

        return jdbc.query(
                "SELECT p.purchase_id, p.player_id, p.item_id, " +
                        "i.name, p.price, p.purchase_date " +
                        "FROM PURCHASE p " +
                        "JOIN ITEM i ON i.item_id = p.item_id " +
                        "WHERE p.player_id = ? " +
                        "ORDER BY p.purchase_id DESC",

                // Преобразуем каждую строку результата SQL-запроса в объект Purchase.
                (rs, rowNum) -> new Purchase(
                        rs.getInt(1),
                        rs.getInt(2),
                        rs.getInt(3),
                        rs.getString(4),
                        rs.getInt(5),
                        rs.getString(6)
                ),

                playerId
        );
    }
}
