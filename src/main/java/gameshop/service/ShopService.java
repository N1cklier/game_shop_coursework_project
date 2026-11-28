package gameshop.service;

// Репозитории для работы с данными игрового магазина.
import gameshop.repository.InventoryRepository;
import gameshop.repository.ItemRepository;
import gameshop.repository.PlayerRepository;
import gameshop.repository.PurchaseRepository;

// DTO для формирования ответа после покупки.
import gameshop.dto.PurchaseResponse;

// Модели предметов, игроков, покупок и записей инвентаря.
import gameshop.model.Item;
import gameshop.model.Player;
import gameshop.model.InventoryEntry;
import gameshop.model.Purchase;

// Исключения бизнес-логики.
import gameshop.exception.ShopException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервисный слой игрового магазина.
 * Содержит бизнес-логику приложения и координирует
 * взаимодействие между контроллерами и репозиториями.
 */
@Service
public class ShopService {

    // Репозитории для доступа к данным.
    private final PlayerRepository players;
    private final ItemRepository items;
    private final InventoryRepository inventory;
    private final PurchaseRepository purchases;

    /**
     * Создаёт сервис и получает необходимые репозитории
     * через конструкторное внедрение зависимостей Spring.
     */
    public ShopService(
            PlayerRepository players,
            ItemRepository items,
            InventoryRepository inventory,
            PurchaseRepository purchases) {

        this.players = players;
        this.items = items;
        this.inventory = inventory;
        this.purchases = purchases;
    }

    // Возвращает полный список доступных предметов магазина.
    public List<Item> getItems() {
        return items.findAll();
    }

    // Находит игрока по идентификатору.
    public Player getPlayer(int id) {
        return players.findById(id).orElseThrow(() -> ShopException.playerNotFound(id));
    }

    // Возвращает инвентарь указанного игрока.
    public List<InventoryEntry> getInventory(int id) {
        getPlayer(id);

        return inventory.findByPlayerId(id);
    }

    // Возвращает историю покупок указанного игрока.
    public List<Purchase> getPurchases(int id) {
        getPlayer(id);

        return purchases.findByPlayerId(id);
    }

    // Выполняет покупку предмета игроком.
    @Transactional
    public PurchaseResponse purchase(int playerId, int itemId) {

        // Проверяем существование игрока.
        getPlayer(playerId);

        // Ищем предмет в каталоге магазина.
        Item item = items.findById(itemId)
                .orElseThrow(() -> ShopException.itemNotFound(itemId));

        // Атомарно списываем средства, если их достаточно.
        // Если списание не выполнено, сообщаем о недостатке средств.
        if (players.debitIfEnough(playerId, item.price()) == 0) {
            throw ShopException.insufficientFunds();
        }

        // Добавляем купленный предмет в инвентарь игрока.
        inventory.addItem(playerId, itemId);

        // Сохраняем информацию о покупке в истории.
        purchases.create(playerId, itemId, item.price());

        // Получаем актуальный баланс после списания средств.
        int balance = getPlayer(playerId).balance();

        // Формируем и возвращаем ответ клиенту.
        return new PurchaseResponse(
                "Покупка успешно выполнена",
                playerId,
                itemId,
                item.name(),
                item.price(),
                balance
        );
    }
}
