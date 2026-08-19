package com.example.data.converter

import androidx.room.TypeConverter
import com.example.data.model.GroupType
import com.example.data.model.ItemPriority

class Converters {
    @TypeConverter
    fun fromGroupType(type: GroupType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toGroupType(value: String?): GroupType? {
        return value?.let { GroupType.fromString(it) }
    }

    @TypeConverter
    fun fromItemPriority(priority: ItemPriority?): String? {
        return priority?.name
    }

    @TypeConverter
    fun toItemPriority(value: String?): ItemPriority? {
        return value?.let { ItemPriority.fromString(it) }
    }
}
