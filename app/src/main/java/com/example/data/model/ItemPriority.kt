package com.example.data.model

enum class ItemPriority(
    val displayName: String,
    val level: Int,
    val colorArgb: Long
) {
    LOW("Low", 1, 0xFF64748B),
    MEDIUM("Medium", 2, 0xFF0284C7),
    HIGH("High", 3, 0xFFEA580C),
    URGENT("Urgent", 4, 0xFFDC2626);

    companion object {
        fun fromString(value: String): ItemPriority {
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}
