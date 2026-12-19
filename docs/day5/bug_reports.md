# Баг-репорты (День 7)

## BUG-01
- **Серьёзность:** Blocker
- **Заголовок:** Аварийное завершение приложения при запуске на Android (`UnsatisfiedLinkError: libsqlitejdbc.so not found`).
- **Шаги воспроизведения:**
    1. Подключить модуль `:core` с `SqliteExpenseRepository` (`org.xerial:sqlite-jdbc`) к `:app`.
    2. Запустить приложение на эмуляторе Android (API 37.0).
- **Ожидаемый результат:** Открывается главный экран списка расходов.
- **Фактический результат:** Приложение падает с диалогом «ExpenseTracker keeps stopping».
- **Статус:** Исправлено (реализован `AndroidSqliteExpenseRepository` на базе `SQLiteOpenHelper` в модуле `:app`).
- **Окружение:** Android Emulator Medium Phone API 37.0, minSdk 24.