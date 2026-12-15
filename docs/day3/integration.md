# Интеграция хранилища данных (SQLite)

## Выбранный механизм
Для постоянного хранения расходов в модуле `:core` используется локальная база данных **SQLite** через драйвер `org.xerial:sqlite-jdbc`.

## Как подключено к ядру
- Бизнес-логика (`ExpenseService`) работает с интерфейсом `ExpenseRepository` (`add`, `delete`, `getAll`), поэтому замена `InMemoryExpenseRepository` на `SqliteExpenseRepository` не потребовала изменения логики расчётов и валидации.
- Поля модели `Expense` отображаются в колонки таблицы `expenses`:
    - `id` (`INTEGER PRIMARY KEY AUTOINCREMENT`) — `Long`
    - `amount` (`TEXT NOT NULL`) — `BigDecimal` через `toPlainString()` для сохранения точности копеек
    - `category` (`TEXT NOT NULL`) — `Category.name`
    - `date` (`TEXT NOT NULL`) — `LocalDate` в ISO-формате (`YYYY-MM-DD`)
    - `comment` (`TEXT NOT NULL DEFAULT ''`) — `String`

## Безопасность и управление ресурсами
- Используются параметризованные запросы (`PreparedStatement` с `?`) — данные подставляются через параметры, а не конкатенацией строк.