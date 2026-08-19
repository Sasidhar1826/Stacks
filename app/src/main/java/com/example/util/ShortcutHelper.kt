package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.widget.Toast
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.MainActivity
import com.example.data.entity.GroupEntity

object ShortcutHelper {

    const val EXTRA_GROUP_ID = "EXTRA_GROUP_ID"

    fun pinGroupShortcut(context: Context, group: GroupEntity): Boolean {
        val shortcutIntent = Intent(Intent.ACTION_VIEW, Uri.parse("stacks://group/${group.id}")).apply {
            setPackage(context.packageName)
            component = ComponentName(context.packageName, MainActivity::class.java.name)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_GROUP_ID, group.id)
        }

        val iconBitmap = createShortcutBitmap(group)
        val icon = IconCompat.createWithBitmap(iconBitmap)

        val shortcutInfo = ShortcutInfoCompat.Builder(context, "group_shortcut_${group.id}")
            .setShortLabel(group.name.take(16))
            .setLongLabel("${group.type.displayName}: ${group.name}")
            .setIcon(icon)
            .setIntent(shortcutIntent)
            .setAlwaysBadged()
            .build()

        // Push as dynamic shortcut first so it's always accessible via long-press on app icon
        try {
            ShortcutManagerCompat.pushDynamicShortcut(context, shortcutInfo)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Try pinning to home screen if supported by launcher
        val isPinSupported = ShortcutManagerCompat.isRequestPinShortcutSupported(context)
        if (isPinSupported) {
            val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, null)
            if (requested) {
                Toast.makeText(
                    context,
                    "Shortcut for \"${group.name}\" added! You can also long-press the Stacks icon to access it.",
                    Toast.LENGTH_LONG
                ).show()
                return true
            }
        }

        Toast.makeText(
            context,
            "Added \"${group.name}\" to App Shortcuts! Long-press the Stacks icon on home screen to pin it.",
            Toast.LENGTH_LONG
        ).show()
        return true
    }

    private fun createShortcutBitmap(group: GroupEntity): Bitmap {
        val size = 128
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = group.colorArgb.toInt()
            style = Paint.Style.FILL
        }

        // Draw rounded rectangle background with subtle corner radius
        val rect = RectF(4f, 4f, (size - 4).toFloat(), (size - 4).toFloat())
        canvas.drawRoundRect(rect, 32f, 32f, paint)

        // Draw initial letter with high contrast white color
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 64f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        val letter = if (group.name.isNotBlank()) group.name.take(1).uppercase() else "S"
        val yPos = (size / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(letter, size / 2f, yPos, textPaint)

        return bitmap
    }
}
