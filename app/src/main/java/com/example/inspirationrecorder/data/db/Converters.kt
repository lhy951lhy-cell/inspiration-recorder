package com.example.inspirationrecorder.data.db

import androidx.room.TypeConverter

/**
 * Room类型转换器
 */
class Converters {

    @TypeConverter
    fun fromInspirationType(value: InspirationType): String {
        return value.name
    }

    @TypeConverter
    fun toInspirationType(value: String): InspirationType {
        return InspirationType.fromString(value)
    }
}
