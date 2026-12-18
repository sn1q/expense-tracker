package ru.tracker.model

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Один расход. Сумма хранится в BigDecimal, чтобы не терять копейки
 * (Double даёт ошибки округления). id = 0 означает «ещё не сохранён».
 */
data class Expense(
    val id: Long = 0,
    val amount: BigDecimal,
    val category: Category,
    val date: LocalDate,
    val comment: String = ""
)
