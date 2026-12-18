package ru.tracker.logic

import ru.tracker.data.ExpenseRepository
import ru.tracker.model.Category
import ru.tracker.model.Expense
import java.math.BigDecimal
import java.time.LocalDate

/** Бизнес-логика трекера. Не зависит ни от Android, ни от способа хранения. */
class ExpenseService(private val repository: ExpenseRepository) {

    /** Добавляет расход. Если сумма неверна, возвращает failure с сообщением. */
    fun addExpense(
        amountText: String,
        category: Category,
        date: LocalDate,
        comment: String = ""
    ): Result<Expense> {
        val amount = ExpenseValidator.parseAmount(amountText).getOrElse {
            return Result.failure(it)
        }
        val expense = Expense(amount = amount, category = category, date = date, comment = comment.trim())
        return Result.success(repository.add(expense))
    }

    fun deleteExpense(id: Long): Boolean = repository.delete(id)

    /** Список расходов, новые сверху. Можно отфильтровать по категории. */
    fun getExpenses(category: Category? = null): List<Expense> =
        repository.getAll()
            .filter { category == null || it.category == category }
            .sortedByDescending { it.date }

    /** Сумма по категориям за период (обе границы включительно). */
    fun totalsByCategory(from: LocalDate, to: LocalDate): Map<Category, BigDecimal> {
        require(!from.isAfter(to)) { "Начало периода позже конца" }
        return repository.getAll()
            .filter { !it.date.isBefore(from) && !it.date.isAfter(to) }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.fold(BigDecimal.ZERO) { sum, e -> sum + e.amount } }
    }

    /** Общая сумма за период. */
    fun totalForPeriod(from: LocalDate, to: LocalDate): BigDecimal =
        totalsByCategory(from, to).values.fold(BigDecimal.ZERO) { sum, v -> sum + v }
}
