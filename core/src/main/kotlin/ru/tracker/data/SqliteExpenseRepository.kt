package ru.tracker.data

import ru.tracker.model.Category
import ru.tracker.model.Expense
import java.math.BigDecimal
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.sql.Statement
import java.time.LocalDate

class SqliteExpenseRepository(
    dbPath: String = "expenses.db"
) : ExpenseRepository {

    private val jdbcUrl: String = "jdbc:sqlite:$dbPath"

    init {
        initTable()
    }

    private fun getConnection(): Connection {
        return try {
            DriverManager.getConnection(jdbcUrl)
        } catch (e: SQLException) {
            throw IllegalStateException("Не удалось подключиться к базе SQLite ($jdbcUrl)", e)
        }
    }

    private fun initTable() {
        val sql = """
            CREATE TABLE IF NOT EXISTS expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount TEXT NOT NULL,
                category TEXT NOT NULL,
                date TEXT NOT NULL,
                comment TEXT NOT NULL DEFAULT ''
            )
        """.trimIndent()

        try {
            getConnection().use { conn ->
                conn.createStatement().use { stmt ->
                    stmt.execute(sql)
                }
            }
        } catch (e: SQLException) {
            throw IllegalStateException("Ошибка создания таблицы expenses", e)
        }
    }

    override fun add(expense: Expense): Expense {
        val sql = """
            INSERT INTO expenses (amount, category, date, comment)
            VALUES (?, ?, ?, ?)
        """.trimIndent()

        try {
            getConnection().use { conn ->
                conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).use { stmt ->
                    stmt.setString(1, expense.amount.toPlainString())
                    stmt.setString(2, expense.category.name)
                    stmt.setString(3, expense.date.toString())
                    stmt.setString(4, expense.comment)

                    val affected = stmt.executeUpdate()
                    if (affected == 0) {
                        throw IllegalStateException("Не удалось добавить расход в базу данных")
                    }

                    stmt.generatedKeys.use { keys ->
                        val newId = if (keys.next()) keys.getLong(1) else expense.id
                        return expense.copy(id = newId)
                    }
                }
            }
        } catch (e: SQLException) {
            throw IllegalStateException("Ошибка записи расхода в SQLite", e)
        }
    }

    override fun delete(id: Long): Boolean {
        val sql = "DELETE FROM expenses WHERE id = ?"

        try {
            getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setLong(1, id)
                    return stmt.executeUpdate() > 0
                }
            }
        } catch (e: SQLException) {
            throw IllegalStateException("Ошибка удаления расхода с id=$id", e)
        }
    }

    override fun getAll(): List<Expense> {
        val sql = "SELECT id, amount, category, date, comment FROM expenses ORDER BY id ASC"
        val result = mutableListOf<Expense>()

        try {
            getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            val id = rs.getLong("id")
                            val amountStr = rs.getString("amount")
                            val categoryStr = rs.getString("category")
                            val dateStr = rs.getString("date")
                            val comment = rs.getString("comment") ?: ""

                            val amount = amountStr.toBigDecimalOrNull()
                                ?: throw IllegalStateException("Некорректное значение суммы в БД: '$amountStr'")
                            val category = try {
                                Category.valueOf(categoryStr)
                            } catch (e: IllegalArgumentException) {
                                throw IllegalStateException("Неизвестная категория в БД: '$categoryStr'", e)
                            }
                            val date = try {
                                LocalDate.parse(dateStr)
                            } catch (e: Exception) {
                                throw IllegalStateException("Некорректная дата в БД: '$dateStr'", e)
                            }

                            result.add(
                                Expense(
                                    id = id,
                                    amount = amount,
                                    category = category,
                                    date = date,
                                    comment = comment
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: SQLException) {
            throw IllegalStateException("Ошибка чтения расходов из SQLite", e)
        }

        return result
    }
}