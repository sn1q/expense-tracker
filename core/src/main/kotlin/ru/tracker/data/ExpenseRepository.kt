package ru.tracker.data

import ru.tracker.model.Expense

/**
 * Слой данных. В день 3 работает InMemoryExpenseRepository,
 * в дни 4-5 его заменит реализация на Room (SQLite).
 * Логика (ExpenseService) знает только об этом интерфейсе.
 */
interface ExpenseRepository {
    fun add(expense: Expense): Expense   // возвращает расход с присвоенным id
    fun delete(id: Long): Boolean        // true, если расход был найден
    fun getAll(): List<Expense>
}
