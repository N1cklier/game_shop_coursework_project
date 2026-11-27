package gameshop.repository;

import gameshop.model.Player;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Репозиторий для работы с игроками.
 * Обеспечивает получение информации об игроках
 * и изменение их баланса в базе данных.
 */
@Repository
public class PlayerRepository {

    // Объект для выполнения SQL-запросов.
    private final JdbcTemplate jdbc;

    public PlayerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Находит игрока по его идентификатору.
    public Optional<Player> findById(int id) {

        return jdbc.query(
                "SELECT player_id, nickname, balance " +
                        "FROM PLAYER WHERE player_id = ?",

                // Преобразуем полученную строку в объект модели Player.
                (rs, rowNum) -> new Player(
                        rs.getInt("player_id"),
                        rs.getString("nickname"),
                        rs.getInt("balance")
                ),

                id
        ).stream().findFirst();
    }

    // Списывает средства с баланса игрока, если имеющихся средств достаточно.
    public int debitIfEnough(int id, int amount) {

        return jdbc.update(
                "UPDATE PLAYER " +
                        "SET balance = balance - ? " +
                        "WHERE player_id = ? AND balance >= ?",
                amount,
                id,
                amount
        );
    }
}
