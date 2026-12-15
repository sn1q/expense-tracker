package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import ru.tracker.data.SqliteExpenseRepository
import ru.tracker.logic.ExpenseService
import ru.tracker.model.Category
import ru.tracker.model.Expense
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeParseException

private enum class Screen {
    LIST, ADD, DETAILS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                val context = LocalContext.current
                val service = remember {
                    ExpenseService(AndroidSqliteExpenseRepository(context))
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExpenseTrackerApp(
                        service = service,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpenseTrackerApp(
    service: ExpenseService,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf(Screen.LIST) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedExpense by remember { mutableStateOf<Expense?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val expenses = remember {
        mutableStateListOf<Expense>().apply { addAll(service.getExpenses()) }
    }

    fun refreshExpenses() {
        expenses.clear()
        expenses.addAll(
            if (selectedCategory == null) service.getExpenses()
            else service.getExpenses(selectedCategory!!)
        )
    }

    when (currentScreen) {
        Screen.LIST -> {
            val totalAmount = expenses.fold(BigDecimal.ZERO) { acc, item -> acc + item.amount }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Расходы",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Button(onClick = {
                        statusMessage = null
                        currentScreen = Screen.ADD
                    }) {
                        Text("+ Добавить")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = {
                            selectedCategory = null
                            refreshExpenses()
                        },
                        label = { Text("Все") }
                    )
                    Category.entries.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                                refreshExpenses()
                            },
                            label = { Text(category.title) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Итого по списку: $totalAmount",
                    style = MaterialTheme.typography.titleMedium
                )

                if (statusMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = statusMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (expenses.isEmpty()) {
                    Text(
                        text = "Расходов пока нет. Нажмите «+ Добавить», чтобы создать запись.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(expenses, key = { it.id }) { expense ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedExpense = expense
                                        statusMessage = null
                                        currentScreen = Screen.DETAILS
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${expense.category.title} • ${expense.date}",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (expense.comment.isNotBlank()) {
                                            Text(
                                                text = expense.comment,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${expense.amount}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Screen.ADD -> {
            var amountText by remember { mutableStateOf("") }
            var category by remember { mutableStateOf(Category.FOOD) }
            var dateText by remember { mutableStateOf(LocalDate.now().toString()) }
            var comment by remember { mutableStateOf("") }
            var errorText by remember { mutableStateOf<String?>(null) }

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Новый расход",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorText = null
                    },
                    label = { Text("Сумма") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Категория", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.entries.forEach { item ->
                        FilterChip(
                            selected = category == item,
                            onClick = { category = item },
                            label = { Text(item.title) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = dateText,
                    onValueChange = {
                        dateText = it
                        errorText = null
                    },
                    label = { Text("Дата (ГГГГ-ММ-ДД)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Комментарий") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { currentScreen = Screen.LIST }) {
                        Text("Отмена")
                    }
                    Button(onClick = {
                        val parsedDate = try {
                            LocalDate.parse(dateText.trim())
                        } catch (_: DateTimeParseException) {
                            errorText = "Введите дату в формате ГГГГ-ММ-ДД"
                            return@Button
                        }

                        val result = service.addExpense(
                            amountText = amountText,
                            category = category,
                            date = parsedDate,
                            comment = comment.trim()
                        )
                        result.onSuccess {
                            refreshExpenses()
                            currentScreen = Screen.LIST
                        }.onFailure { throwable ->
                            errorText = throwable.message ?: "Ошибка сохранения расхода"
                        }
                    }) {
                        Text("Сохранить")
                    }
                }
            }
        }

        Screen.DETAILS -> {
            val expense = selectedExpense
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Детали расхода",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (expense == null) {
                    Text("Запись не выбрана")
                } else {
                    Text("ID: ${expense.id}")
                    Text("Категория: ${expense.category.title}")
                    Text("Сумма: ${expense.amount}")
                    Text("Дата: ${expense.date}")
                    Text("Комментарий: ${expense.comment.ifBlank { "—" }}")

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        onClick = {
                            try {
                                service.deleteExpense(expense.id)
                                statusMessage = null
                            } catch (e: Exception) {
                                statusMessage = e.message ?: "Ошибка удаления"
                            }
                            refreshExpenses()
                            currentScreen = Screen.LIST
                        }
                    ) {
                        Text("Удалить")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(onClick = { currentScreen = Screen.LIST }) {
                    Text("Назад к списку")
                }
            }
        }
    }
}