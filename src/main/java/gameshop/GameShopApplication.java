package gameshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Главный класс приложения Game Shop.
 * Запускает Spring Boot и инициирует автоматическую
 * настройку приложения, а также поиск его компонентов.
 */
@SpringBootApplication
public class GameShopApplication {
    public static void main(String[] args) {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Не удалось создать папку data для базы данных", e
            );
        }

        SpringApplication.run(GameShopApplication.class, args);
    }
}