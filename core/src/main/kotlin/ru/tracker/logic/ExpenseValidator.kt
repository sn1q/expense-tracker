package ru.tracker.logic

import java.math.BigDecimal

/** Проверка ввода. Сообщения об ошибках показываются пользователю как есть. */
object ExpenseValidator {

    /** Превращает введённый текст в сумму или возвращает ошибку с понятным сообщением. */
    fun parseAmount(text: String): Result<BigDecimal> {
        val clean = text.trim().replace(',', '.')
        if (clean.isEmpty()) return fail("Введите сумму")
        val amount = clean.toBigDecimalOrNull() ?: return fail("Сумма должна быть числом")
        if (amount.signum() <= 0) return fail("Сумма должна быть больше нуля")
        if (amount.scale() > 2) return fail("Не больше двух знаков после запятой")
        return Result.success(amount)
    }

    private fun fail(message: String): Result<BigDecimal> =
        Result.failure(IllegalArgumentException(message))
}
