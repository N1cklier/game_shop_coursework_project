package gameshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс приложения Game Shop.
 * Запускает Spring Boot и инициирует автоматическую
 * настройку приложения, а также поиск его компонентов.
 */
@SpringBootApplication
public class GameShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(GameShopApplication.class, args);
    }
}