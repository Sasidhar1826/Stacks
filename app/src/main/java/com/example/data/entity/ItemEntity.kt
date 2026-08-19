package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.ItemPriority

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = GroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupId"])]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val groupId: Long,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false,
    val priority: ItemPriority = ItemPriority.MEDIUM,
    val dueDate: Long? = null,
    val quantity: String? = null,
    val categoryTag: String? = null,
    val url: String? = null,
    val estimatedMinutes: Int? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
