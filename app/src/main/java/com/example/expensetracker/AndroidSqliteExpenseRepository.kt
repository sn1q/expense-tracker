package com.example.expensetracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import ru.tracker.data.ExpenseRepository
import ru.tracker.model.Category
import ru.tracker.model.Expense
import java.math.BigDecimal
import java.time.LocalDate

class AndroidSqliteExpenseRepository(
    context: Context,
    dbName: String = "expenses.db"
) : SQLiteOpenHelper(context.applicationContext, dbName, null, 1), ExpenseRepository {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount TEXT NOT NULL,
                category TEXT NOT NULL,
                date TEXT NOT NULL,
                comment TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS expenses")
        onCreate(db)
    }

    override fun add(expense: Expense): Expense {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("amount", expense.amount.toPlainString())
            put("category", expense.category.name)
            put("date", expense.date.toString())
            put("comment", expense.comment)
        }
        val newId = db.insertOrThrow("expenses", null, values)
        return expense.copy(id = newId)
    }

    override fun delete(id: Long): Boolean {
        val db = writableDatabase
        val deletedRows = db.delete("expenses", "id = ?", arrayOf(id.toString()))
        return deletedRows > 0
    }

    override fun getAll(): List<Expense> {
        val db = readableDatabase
        val result = mutableListOf<Expense>()
        db.rawQuery(
            "SELECT id, amount, category, date, comment FROM expenses ORDER BY date DESC, id DESC",
            null
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val amountIdx = cursor.getColumnIndexOrThrow("amount")
            val categoryIdx = cursor.getColumnIndexOrThrow("category")
            val dateIdx = cursor.getColumnIndexOrThrow("date")
            val commentIdx = cursor.getColumnIndexOrThrow("comment")

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idIdx)
                val amount = BigDecimal(cursor.getString(amountIdx))
                val category = Category.valueOf(cursor.getString(categoryIdx))
                val date = LocalDate.parse(cursor.getString(dateIdx))
                val comment = cursor.getString(commentIdx) ?: ""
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
        return result
    }
}

