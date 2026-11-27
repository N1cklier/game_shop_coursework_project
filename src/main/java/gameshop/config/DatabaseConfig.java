package gameshop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;

/**
 * Конфигурация управления транзакциями базы данных.
 * Определяет менеджер транзакций, который используется
 * Spring для управления операциями с базой данных.
 */
@Configuration
public class DatabaseConfig {

    /**
     * Создаёт и регистрирует менеджер транзакций.
     * DataSourceTransactionManager управляет транзакциями
     * JDBC на основе используемого источника данных.
     * Благодаря этому операции, выполняемые внутри метода
     * с аннотацией @Transactional, могут быть подтверждены
     * или отменены как единая транзакция.
     */
    @Bean
    PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
