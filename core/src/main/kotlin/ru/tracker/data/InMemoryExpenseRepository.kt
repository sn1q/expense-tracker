package ru.tracker.data

import ru.tracker.model.Expense

/** Временное хранилище в памяти: данные пропадают при закрытии программы. */
class InMemoryExpenseRepository : ExpenseRepository {
    private val items = mutableListOf<Expense>()
    private var nextId = 1L

    override fun add(expense: Expense): Expense {
        val saved = expense.copy(id = nextId++)
        items.add(saved)
        return saved
    }

    override fun delete(id: Long): Boolean = items.removeIf { it.id == id }

    override fun getAll(): List<Expense> = items.toList()
}
