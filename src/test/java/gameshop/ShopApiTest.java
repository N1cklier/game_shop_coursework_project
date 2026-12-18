package gameshop;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Интеграционные тесты REST API игрового магазина.
 * Проверяют работу приложения через HTTP-запросы,
 * включая взаимодействие контроллеров, сервисов,
 * репозиториев и базы данных SQLite.
 */
@SpringBootTest(properties = {
        // Используется отдельная база SQLite в оперативной памяти.
        // Она не изменяет основную базу данных проекта.
        "spring.datasource.url=jdbc:sqlite:file:shop-test?mode=memory&cache=shared"
})
@AutoConfigureMockMvc
class ShopApiTest {

    // Инструмент для отправки HTTP-запросов без запуска
    // отдельного сервера и реального HTTP-клиента.
    @Autowired
    MockMvc mvc;

    // Инструмент для непосредственного выполнения SQL-запросов
    // при подготовке и проверке тестовых данных.
    @Autowired
    JdbcTemplate jdbc;

    // Подготавливает базу данных перед каждым тестом.
    @BeforeEach
    void resetData() {

        // Удаляем триггер, который используется в тесте проверки отката транзакции.
        jdbc.execute("DROP TRIGGER IF EXISTS fail_purchase");

        // Удаляем историю покупок.
        jdbc.update("DELETE FROM PURCHASE");

        // Очищаем инвентарь игроков.
        jdbc.update("DELETE FROM INVENTORY");

        // Восстанавливаем начальный баланс игрока с ID 1.
        jdbc.update("UPDATE PLAYER SET balance=1000 WHERE player_id=1"
        );
    }

    /**
     * Удаляет тестовый триггер после выполнения теста.
     * Это предотвращает влияние искусственно созданной
     * ошибки на другие тестовые сценарии.
     */
    @AfterEach
    void cleanup() {
        jdbc.execute("DROP TRIGGER IF EXISTS fail_purchase");
    }

    /**
     * Проверяет доступность каталога предметов.
     * Ожидается HTTP 200 и наличие идентификатора
     * первого предмета в JSON-ответе.
     */
    @Test
    void catalogIsAvailable() throws Exception {

        mvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemId").exists());
    }

    /**
     * Проверяет успешное выполнение покупки.
     * Дополнительно проверяется изменение баланса,
     * добавление предмета в инвентарь и создание
     * записи в истории покупок.
     */
    @Test
    void successfulPurchaseUpdatesProfileInventoryAndHistory()
            throws Exception {

        // Отправляем запрос на покупку предмета с ID 1 игроком с ID 1.
        mvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":1,\"itemId\":1}"))
                // Ожидаем HTTP 201 Created.
                .andExpect(status().isCreated())

                // Проверяем баланс после списания 150 единиц.
                .andExpect(jsonPath("$.balance").value(850));

        // Проверяем обновлённый баланс в профиле игрока.
        mvc.perform(get("/api/players/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(850));

        // Проверяем, что предмет появился в инвентаре в количестве одной единицы.
        mvc.perform(get("/api/players/1/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].quantity").value(1));

        // Проверяем, что покупка записана в историю с правильной стоимостью.
        mvc.perform(get("/api/players/1/purchases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].price").value(150));
    }

    /**
     * Проверяет обработку запроса несуществующего игрока.
     * Ожидается HTTP 404 Not Found и соответствующий
     * код ошибки PLAYER_NOT_FOUND.
     */
    @Test
    void unknownPlayerReturnsNotFound() throws Exception {

        mvc.perform(get("/api/players/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PLAYER_NOT_FOUND"));
    }

    /**
     * Проверяет отказ при покупке несуществующего товара известным игроком.
     * Ожидается HTTP 404 Not Found, неизменный баланс и пустой инвентарь.
     */
    @Test
    void purchaseMissingItemReturnsNotFoundAndLeavesAccountUnchanged()
            throws Exception {

        mvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":1,\"itemId\":999}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"));

        mvc.perform(get("/api/players/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000));

        mvc.perform(get("/api/players/1/inventory"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    /**
     * Проверяет отказ в покупке при недостатке средств.
     * После неудачной операции баланс должен остаться
     * неизменным, а инвентарь — пустым.
     */
    @Test
    void insufficientBalanceDoesNotChangeAccount()
            throws Exception {

        // Устанавливаем игроку баланс 50, которого недостаточно для покупки предмета за 150.
        jdbc.update(
                "UPDATE PLAYER SET balance=50 WHERE player_id=1"
        );

        // Пытаемся приобрести предмет.
        mvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":1,\"itemId\":1}")
                )
                // Ожидаем HTTP 409 Conflict.
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_FUNDS"));

        // Проверяем, что баланс не изменился.
        mvc.perform(get("/api/players/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(50));

        // Проверяем, что предмет не был добавлен в инвентарь.
        mvc.perform(get("/api/players/1/inventory"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    /**
     * Проверяет откат транзакции при ошибке
     * добавления покупки в историю.
     * Искусственно создаётся SQLite-триггер,
     * запрещающий добавление записей в таблицу PURCHASE.
     * После ошибки списание средств и изменение
     * инвентаря должны быть отменены.
     */
    @Test
    void failedHistoryInsertRollsBackDebitAndInventoryChange()
            throws Exception {

        // Создаём триггер, который принудительно вызывает
        // ошибку при добавлении записи в таблицу PURCHASE.
        jdbc.execute(
                "CREATE TRIGGER fail_purchase " +
                        "BEFORE INSERT ON PURCHASE " +
                        "BEGIN " +
                        "SELECT RAISE(ABORT, 'forced test error'); " +
                        "END"
        );

        // Пытаемся выполнить покупку.
        mvc.perform(post("/api/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":1,\"itemId\":1}")
                )
                // Ожидаем серверную ошибку HTTP 5xx.
                .andExpect(status().is5xxServerError());

        // Проверяем, что списание средств было отменено.
        mvc.perform(get("/api/players/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000));

        // Проверяем, что предмет не появился в инвентаре.
        mvc.perform(get("/api/players/1/inventory"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        // Проверяем, что запись о покупке не появилась в истории.
        mvc.perform(get("/api/players/1/purchases"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
