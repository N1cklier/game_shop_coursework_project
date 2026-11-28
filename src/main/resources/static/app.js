/*
 * Идентификатор игрока, для которого отображаются
 * профиль, баланс, инвентарь и история покупок.
 */
const PLAYER_ID = 1;

/*
 * Форматирует числовое значение игровой валюты
 * с разделителями разрядов в соответствии с русской локалью.
 */
const money = n => `${n.toLocaleString('ru-RU')} ◈`;

/*
 * Универсальная функция отправки запросов к REST API.
 *
 * Выполняет HTTP-запрос, получает JSON-ответ
 * и проверяет успешность выполнения операции.
 *
 * Если сервер возвращает ошибку, создаётся исключение
 * с сообщением, полученным от сервера.
 */
async function api(url, options = {}) {
    const r = await fetch(url, {
        headers: {
            'Content-Type': 'application/json'
        },
        ...options
    });

    // Получение JSON-ответа сервера.
    const data = await r.json().catch(() => ({
        message: 'Ошибка ответа сервера'
    }));

    // Обработка HTTP-ошибок.
    if (!r.ok) {
        throw new Error(data.message || 'Ошибка запроса');
    }

    return data;
}

/*
 * Отображает всплывающее уведомление пользователю.
 *
 * Используется для информирования об успешных операциях
 * и возникших ошибках.
 */
function notice(message, bad = false) {
    const el = document.querySelector('#notice');

    // Если на странице нет контейнера уведомлений,
    // завершить выполнение функции.
    if (!el) return;

    el.textContent = message;
    el.className = 'notice show' + (bad ? ' error' : '');

    // Скрытие уведомления через 4,5 секунды.
    setTimeout(() => el.className = 'notice', 4500);
}

/*
 * Загружает каталог предметов и баланс игрока.
 *
 * Отправляет параллельные запросы на получение
 * списка предметов и информации об игроке.
 * После получения данных формирует карточки каталога.
 */
async function loadShop() {
    const host = document.querySelector('#items');

    // Проверка наличия каталога на текущей странице.
    if (!host) return;

    try {
        // Одновременное получение каталога и профиля игрока.
        const [items, p] = await Promise.all([
            api('/api/items'),
            api(`/api/players/${PLAYER_ID}`)
        ]);

        // Отображение текущего баланса игрока.
        document.querySelector('#balance').textContent = money(p.balance);

        // Формирование HTML-карточек предметов.
        host.innerHTML = items.map(x => `
            <article class="item-card">
                <div class="item-art">✦</div>
                
                <div class="item-info">
                    <span class="tag">ИГРОВОЙ ПРЕДМЕТ</span>

                    <h3>${escapeHtml(x.name)}</h3>

                    <p>${escapeHtml(x.description || '')}</p>

                    <div class="buy-row">
                        <strong>${money(x.price)}</strong>

                        <button onclick="buy(${x.itemId})">
                            Купить
                        </button>
                    </div>
                </div>
            </article>
        `).join('');

    } catch (e) {
        // Отображение ошибки загрузки каталога.
        host.textContent = e.message;
    }
}

/*
 * Выполняет покупку предмета.
 *
 * Отправляет POST-запрос на сервер с идентификаторами
 * игрока и приобретаемого предмета.
 *
 * После успешной покупки показывает уведомление
 * и обновляет каталог вместе с балансом.
 */
async function buy(itemId) {
    try {
        const result = await api('/api/purchases', {
            method: 'POST',
            body: JSON.stringify({
                playerId: PLAYER_ID,
                itemId
            })
        });

        // Уведомление об успешной покупке.
        notice(
            `${result.message}: ${result.itemName}. Остаток: ${money(result.balance)}`
        );

        // Обновление каталога и баланса после покупки.
        await loadShop();

    } catch (e) {
        // Отображение сообщения об ошибке покупки.
        notice(e.message, true);
    }
}

/*
 * Экранирует специальные HTML-символы.
 *
 * Предотвращает внедрение HTML-разметки и выполнение
 * вредоносного кода при отображении текстовых данных,
 * полученных от сервера.
 */
function escapeHtml(s) {
    return String(s).replace(/[&<>"']/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[c]));
}

/*
 * Загружает информацию о профиле игрока.
 *
 * Получает данные через REST API и отображает
 * имя игрока, идентификатор и текущий баланс.
 */
async function loadProfile() {
    const el = document.querySelector('#profile');

    // Проверка наличия контейнера профиля.
    if (!el) return;

    try {
        const p = await api(`/api/players/${PLAYER_ID}`);

        // Формирование содержимого профиля.
        el.innerHTML = `
            <div class="profile-avatar">
                ${escapeHtml(p.nickname.slice(0, 1).toUpperCase())}
            </div>
            
            <div>
                <span class="tag">ИГРОВОЙ ПРОФИЛЬ</span>
                
                <h2>${escapeHtml(p.nickname)}</h2>
                
                <p class="muted">
                    Идентификатор игрока: ${p.playerId}
                </p>
                
                <div class="profile-balance">
                    ${money(p.balance)}
                </div>
                
                <p class="muted">
                    Текущий баланс виртуальной валюты
                </p>
            </div>
        `;

    } catch (e) {
        // Отображение ошибки загрузки профиля.
        el.textContent = e.message;
    }
}

/*
 * Загружает инвентарь игрока.
 *
 * Получает список приобретённых предметов
 * и отображает их названия и количество.
 */
async function loadInventory() {
    const el = document.querySelector('#inventory');

    // Проверка наличия контейнера инвентаря.
    if (!el) return;

    try {
        const rows = await api(
            `/api/players/${PLAYER_ID}/inventory`
        );

        // Если инвентарь не пуст, формируется таблица.
        // Иначе отображается информационное сообщение.
        el.innerHTML = rows.length
            ? `
                <table>
                    <thead>
                        <tr>
                            <th>Предмет</th>
                            <th>Количество</th>
                        </tr>
                    </thead>
                    
                    <tbody>
                        ${rows.map(x => `
                            <tr>
                                <td>${escapeHtml(x.itemName)}</td>
                                <td>${x.quantity}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `
            : `
                <p class="muted">
                    Инвентарь пока пуст. Перейдите в магазин,
                    чтобы приобрести предметы.
                </p>
            `;

    } catch (e) {
        // Отображение ошибки загрузки инвентаря.
        el.textContent = e.message;
    }
}

/*
 * Загружает историю покупок игрока.
 *
 * Получает список совершённых покупок
 * и отображает идентификаторы, названия предметов,
 * списанную стоимость и дату операции.
 */
async function loadHistory() {
    const el = document.querySelector('#history');

    // Проверка наличия контейнера истории покупок.
    if (!el) return;

    try {
        const rows = await api(
            `/api/players/${PLAYER_ID}/purchases`
        );

        // Если покупки существуют, формируется таблица истории.
        // В противном случае отображается сообщение об отсутствии покупок.
        el.innerHTML = rows.length
            ? `
                <table>
                    <thead>
                        <tr>
                            <th>№</th>
                            <th>Предмет</th>
                            <th>Списано</th>
                            <th>Дата и время</th>
                        </tr>
                    </thead>
                    
                    <tbody>
                        ${rows.map(x => `
                            <tr>
                                <td>${x.purchaseId}</td>
                                <td>${escapeHtml(x.itemName)}</td>
                                <td>${money(x.price)}</td>
                                <td>${escapeHtml(x.purchaseDate.replace('T', ' '))}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            `
            : `
                <p class="muted">
                    Покупок пока нет.
                </p>
            `;

    } catch (e) {
        // Отображение ошибки загрузки истории покупок.
        el.textContent = e.message;
    }
}

/*
 * Обработчик события загрузки HTML-документа.
 *
 * После полной загрузки страницы запускает функции
 * получения данных для соответствующих разделов.
 *
 * Проверки наличия элементов внутри функций позволяют
 * использовать один JavaScript-файл на всех страницах.
 */
document.addEventListener('DOMContentLoaded', () => {
    loadShop();
    loadProfile();
    loadInventory();
    loadHistory();
});
