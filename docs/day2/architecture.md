# Архитектура: Трекер расходов

## Слои

| Слой | Что делает | Где находится |
|---|---|---|
| UI | Экраны, ввод и показ данных (дни 6) | модуль app (Android) |
| Бизнес-логика | Правила: проверка суммы, суммы по категориям, фильтр | `ExpenseService`, `ExpenseValidator` |
| Данные | Хранение расходов (дни 4-5: Room / SQLite) | `ExpenseRepository` и его реализации |

Ядро (логика и модели) лежит в отдельном модуле `core`, чистом Kotlin без Android. Поэтому его можно запускать и проверять без эмулятора. UI позже будет вызывать `ExpenseService`, а слой данных меняется без правок логики: сейчас `InMemoryExpenseRepository`, потом реализация на Room.

## Структура модуля

```
core/src/main/kotlin/ru/tracker/
├── Main.kt                       консольная проверка ядра
├── model/
│   ├── Category.kt               категории расходов
│   └── Expense.kt                модель расхода
├── data/
│   ├── ExpenseRepository.kt      интерфейс хранилища
│   └── InMemoryExpenseRepository.kt   хранилище в памяти (день 3)
└── logic/
    ├── ExpenseValidator.kt       проверка ввода суммы
    └── ExpenseService.kt         бизнес-логика
```

## Диаграмма классов

```mermaid
classDiagram
    class Category {
        <<enumeration>>
        FOOD
        TRANSPORT
        ENTERTAINMENT
        STUDY
        OTHER
        +title: String
    }
    class Expense {
        +id: Long
        +amount: BigDecimal
        +category: Category
        +date: LocalDate
        +comment: String
    }
    class ExpenseRepository {
        <<interface>>
        +add(expense) Expense
        +delete(id) Boolean
        +getAll() List~Expense~
    }
    class InMemoryExpenseRepository {
        -items: MutableList~Expense~
        -nextId: Long
    }
    class ExpenseValidator {
        <<object>>
        +parseAmount(text) Result~BigDecimal~
    }
    class ExpenseService {
        +addExpense(amountText, category, date, comment) Result~Expense~
        +deleteExpense(id) Boolean
        +getExpenses(category) List~Expense~
        +totalsByCategory(from, to) Map
        +totalForPeriod(from, to) BigDecimal
    }
    ExpenseRepository <|.. InMemoryExpenseRepository
    ExpenseService --> ExpenseRepository
    ExpenseService --> ExpenseValidator
    Expense --> Category
    ExpenseRepository ..> Expense
```

## Сценарий 1. Добавление расхода

```mermaid
sequenceDiagram
    actor Пользователь
    participant UI
    participant Service as ExpenseService
    participant Validator as ExpenseValidator
    participant Repo as ExpenseRepository
    Пользователь->>UI: вводит сумму, категорию, дату
    UI->>Service: addExpense(amountText, category, date, comment)
    Service->>Validator: parseAmount(amountText)
    alt сумма неверна
        Validator-->>Service: failure(сообщение)
        Service-->>UI: failure(сообщение)
        UI-->>Пользователь: показывает ошибку
    else сумма верна
        Validator-->>Service: success(amount)
        Service->>Repo: add(expense)
        Repo-->>Service: expense с id
        Service-->>UI: success(expense)
        UI-->>Пользователь: расход появляется в списке
    end
```

## Сценарий 2. Отчёт за период

```mermaid
sequenceDiagram
    actor Пользователь
    participant UI
    participant Service as ExpenseService
    participant Repo as ExpenseRepository
    Пользователь->>UI: выбирает период
    UI->>Service: totalsByCategory(from, to)
    Service->>Repo: getAll()
    Repo-->>Service: список расходов
    Service->>Service: оставляет расходы с датой в периоде
    Service->>Service: группирует по категории и суммирует
    Service-->>UI: категория -> сумма
    UI-->>Пользователь: показывает отчёт
```

## Сценарий 3. Удаление расхода

```mermaid
sequenceDiagram
    actor Пользователь
    participant UI
    participant Service as ExpenseService
    participant Repo as ExpenseRepository
    Пользователь->>UI: нажимает «удалить»
    UI->>Service: deleteExpense(id)
    Service->>Repo: delete(id)
    Repo-->>Service: true / false
    Service-->>UI: результат
    UI-->>Пользователь: расход исчезает из списка и отчёта
```

## Принятые решения

- **BigDecimal для суммы**, а не Double: у Double бывают ошибки округления, а для денег они недопустимы.
- **Result вместо исключений** при вводе пользователя: неверная сумма это обычная ситуация, а не сбой программы.
- **Интерфейс ExpenseRepository**: логика не знает, где лежат данные, поэтому на днях 4-5 можно подключить Room без переписывания ядра.
- **Ядро без Android**: проще проверять и писать тесты (день 7).

## Что реализовано в день 3

Все функции категории Must: добавить расход, посмотреть список, удалить расход, сумма по категориям за период. Из категории Should уже есть фильтр по категории. Редактирование расхода будет добавлено позже.
