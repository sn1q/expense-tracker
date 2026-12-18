package ru.tracker.model

/** Категории расходов. title показывается пользователю. */
enum class Category(val title: String) {
    FOOD("Еда"),
    TRANSPORT("Транспорт"),
    ENTERTAINMENT("Развлечения"),
    STUDY("Учёба"),
    OTHER("Другое")
}
