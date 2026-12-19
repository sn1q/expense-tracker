# Руководство программиста

## Структура проекта
- `:core` — бизнес-логика (`ExpenseService`), модели (`Expense`, `Category`), интерфейс `ExpenseRepository`, десктопная реализация `SqliteExpenseRepository`.
- `:app` — Android-приложение на Jetpack Compose (`MainActivity.kt`) и нативный репозиторий `AndroidSqliteExpenseRepository` на базе `SQLiteOpenHelper`.
- `docs/` — проектная и эксплуатационная документация, скриншоты, тест-план, баг-репорты.
- `tests/` — модульные тесты.

## Зависимости
- Kotlin, Jetpack Compose (Material 3), Android Gradle Plugin.
- Android `SQLiteOpenHelper` (в `:app`) и `sqlite-jdbc` (только в `:core`).

## Сборка и запуск тестов
- Синхронизировать Gradle (`Sync Project with Gradle Files`).
- Сборка и запуск Android-приложения: выбрать конфигурацию `app` и нажать **Run**.
- Запуск тестов: `./gradlew test`.