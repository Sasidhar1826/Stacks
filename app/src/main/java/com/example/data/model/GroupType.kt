package com.example.data.model

enum class GroupType(
    val displayName: String,
    val defaultIconName: String,
    val defaultColor: Long
) {
    TASKS("Tasks", "checklist", 0xFF2563EB),
    SHOPPING("Shopping", "shopping_cart", 0xFF059669),
    READ_LATER("Read Later", "bookmark", 0xFFD97706),
    NOTES("Notes", "description", 0xFF7C3AED);

    companion object {
        fun fromString(value: String): GroupType {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: TASKS
        }
    }
}
