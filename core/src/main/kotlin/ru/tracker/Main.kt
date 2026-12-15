package ru.tracker

import ru.tracker.data.SqliteExpenseRepository
import ru.tracker.logic.ExpenseService
import ru.tracker.model.Category
import java.time.LocalDate

fun main() {
    System.setOut(java.io.PrintStream(System.out, true, "UTF-8"))

    val service = ExpenseService(SqliteExpenseRepository("test_expenses.db"))

    println("Сценарий 1. Добавление расходов")
    val a = service.addExpense("250,50", Category.FOOD, LocalDate.of(2026, 12, 10), "обед")
    val b = service.addExpense("100", Category.TRANSPORT, LocalDate.of(2026, 12, 11))
    val c = service.addExpense("400", Category.FOOD, LocalDate.of(2026, 11, 20), "продукты")
    println("  Добавлено: ${listOf(a, b, c).count { it.isSuccess }} из 3")

    println("Сценарий 2. Неверная сумма")
    for (bad in listOf("", "0", "-50", "abc", "10.555")) {
        val r = service.addExpense(bad, Category.OTHER, LocalDate.of(2026, 12, 12))
        println("  \"$bad\" -> ${r.exceptionOrNull()?.message ?: "ПРИНЯТО (ошибка!)"}")
    }

    println("Сценарий 3. Список (новые сверху)")
    service.getExpenses().forEach { println("  ${it.date} ${it.category.title} ${it.amount}") }

    println("Сценарий 4. Сумма по категориям за 01.12-31.12")
    service.totalsByCategory(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))
        .forEach { (cat, sum) -> println("  ${cat.title}: $sum") }
    println("  Итого: ${service.totalForPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))}")

    println("Сценарий 5. Удаление")
    val id = a.getOrNull()!!.id
    println("  Удалён id=$id: ${service.deleteExpense(id)}")
    println("  Удалить повторно: ${service.deleteExpense(id)}")
    println("  Итого после удаления: ${service.totalForPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31))}")

    println("Сценарий 6. Фильтр по категории")
    println("  Еда: ${service.getExpenses(Category.FOOD).size} шт.")

    println("Сценарий 7. Неверный период")
    try {
        service.totalsByCategory(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1))
    } catch (e: IllegalArgumentException) {
        println("  Ошибка: ${e.message}")
    }
}
