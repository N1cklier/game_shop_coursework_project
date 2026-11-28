package gameshop.controller;

import gameshop.dto.PurchaseRequest;
import gameshop.dto.PurchaseResponse;
import gameshop.model.InventoryEntry;
import gameshop.model.Item;
import gameshop.model.Player;
import gameshop.model.Purchase;
import gameshop.service.ShopService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-контроллер игрового магазина.
 * Обрабатывает HTTP-запросы, связанные с получением
 * каталога предметов, просмотром информации об игроке,
 * инвентаря, истории покупок и совершением покупок.
 * Все маршруты контроллера имеют общий префикс /api.
 */
@RestController
@RequestMapping("/api")
public class ShopController {

    // Сервис, содержащий бизнес-логику игрового магазина.
    private final ShopService service;

    public ShopController(ShopService service) {
        this.service = service;
    }

    /** Возвращает каталог доступных предметов.
     * GET /api/items
     */
    @GetMapping("/items")
    public List<Item> items() {
        return service.getItems();
    }

    /**
     * Возвращает информацию об игроке.
     * GET /api/players/{id}
     */
    @GetMapping("/players/{id}")
    public Player player(@PathVariable int id) {
        return service.getPlayer(id);
    }

    /**
     * Возвращает содержимое инвентаря игрока.
     * GET /api/players/{id}/inventory
     */
    @GetMapping("/players/{id}/inventory")
    public List<InventoryEntry> inventory(@PathVariable int id) {
        return service.getInventory(id);
    }

    /**
     * Возвращает историю покупок игрока.
     * GET /api/players/{id}/purchases
     */
    @GetMapping("/players/{id}/purchases")
    public List<Purchase> purchases(@PathVariable int id) {
        return service.getPurchases(id);
    }

    /**
     * Выполняет покупку предмета.
     * POST /api/purchases
     */
    @PostMapping("/purchases")
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseResponse purchase(@Valid @RequestBody PurchaseRequest request) {

        return service.purchase(
                request.playerId(),
                request.itemId()
        );
    }
}
