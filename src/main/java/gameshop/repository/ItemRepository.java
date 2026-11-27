package gameshop.repository;

import gameshop.model.Item;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с предметами магазина.
 * Обеспечивает получение полного каталога
 * и поиск отдельных предметов по идентификатору.
 */
@Repository
public class ItemRepository {

    // Объект для выполнения SQL-запросов.
    private final JdbcTemplate jdbc;

    public ItemRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Получает полный список предметов магазина.
     * Предметы сортируются по идентификатору.
     */
    public List<Item> findAll() {

        return jdbc.query(
                "SELECT item_id, name, price, description " +
                        "FROM ITEM ORDER BY item_id",

                // Преобразуем строки результата в объекты модели Item.
                (rs, rowNum) -> new Item(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("price"),
                        rs.getString("description")
                )
        );
    }

    // Находит предмет по его идентификатору.
    public Optional<Item> findById(int id) {

        return jdbc.query(
                "SELECT item_id, name, price, description " +
                        "FROM ITEM WHERE item_id = ?",

                // Преобразуем строку результата в объект модели Item.
                (rs, rowNum) -> new Item(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("price"),
                        rs.getString("description")
                ),

                id
        ).stream().findFirst();
    }
}
