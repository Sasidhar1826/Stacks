package com.example.util

import androidx.compose.ui.graphics.Color

data class ColorOption(
    val name: String,
    val argb: Long,
    val color: Color
)

object ColorHelper {
    val colorPalette: List<ColorOption> = listOf(
        ColorOption("Blue", 0xFF2563EB, Color(0xFF2563EB)),
        ColorOption("Indigo", 0xFF4F46E5, Color(0xFF4F46E5)),
        ColorOption("Cyan", 0xFF0284C7, Color(0xFF0284C7)),
        ColorOption("Teal", 0xFF0D9488, Color(0xFF0D9488)),
        ColorOption("Emerald", 0xFF059669, Color(0xFF059669)),
        ColorOption("Green", 0xFF16A34A, Color(0xFF16A34A)),
        ColorOption("Amber", 0xFFD97706, Color(0xFFD97706)),
        ColorOption("Orange", 0xFFEA580C, Color(0xFFEA580C)),
        ColorOption("Rose", 0xFFE11D48, Color(0xFFE11D48)),
        ColorOption("Purple", 0xFF7C3AED, Color(0xFF7C3AED)),
        ColorOption("Violet", 0xFF9333EA, Color(0xFF9333EA)),
        ColorOption("Slate", 0xFF475569, Color(0xFF475569))
    )

    fun getColor(argb: Long): Color {
        return colorPalette.find { it.argb == argb }?.color ?: Color(argb)
    }
}
