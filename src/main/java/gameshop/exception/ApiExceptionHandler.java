package gameshop.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

/**
 * Глобальный обработчик исключений REST API.
 * Перехватывает ошибки, возникающие при обработке запросов,
 * и преобразует их в HTTP-ответы с JSON-сообщениями.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /**
     * Обрабатывает ошибки бизнес-логики магазина.
     * Например, отсутствие игрока, отсутствие предмета
     * или недостаток средств для покупки.
     * HTTP-ответ с кодом ошибки и сообщением
     */
    @ExceptionHandler(ShopException.class)
    ResponseEntity<?> handleShop(ShopException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Map.of(
                "timestamp", Instant.now().toString(),
                "code", ex.getCode(),
                "message", ex.getMessage()
        ));
    }

    /**
     * Обрабатывает ошибки проверки входных данных.
     * Возникают, если идентификаторы игрока или предмета
     * не соответствуют ограничениям.
     * HTTP-ответ со статусом 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "code", "INVALID_REQUEST",
                "message", "Идентификаторы игрока и предмета должны быть положительными числами"
        ));
    }

    /**
     * Обрабатывает ошибки взаимодействия с базой данных.
     * Например, нарушение ограничений SQLite,
     * ошибки выполнения SQL-запросов и другие
     * исключения Spring JDBC.
     * HTTP-ответ со статусом 500
     */
    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<?> handleDatabase(DataAccessException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "timestamp", Instant.now().toString(),
                "code", "DATABASE_ERROR",
                "message", "Внутренняя ошибка при обработке запроса к базе данных"
        ));
    }
}
