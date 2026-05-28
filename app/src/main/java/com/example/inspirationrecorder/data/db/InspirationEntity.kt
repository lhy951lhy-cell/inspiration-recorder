package com.example.inspirationrecorder.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 灵感记录实体
 */
@Entity(tableName = "inspirations")
data class InspirationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 灵感标题 */
    @ColumnInfo(name = "title")
    val title: String,

    /** 文字内容 */
    @ColumnInfo(name = "content")
    val content: String = "",

    /** 记录类型：text / audio / photo */
    @ColumnInfo(name = "type")
    val type: InspirationType,

    /** 标签列表，以逗号分隔存储 */
    @ColumnInfo(name = "tags")
    val tags: String = "",

    /** 音频文件路径（仅audio类型有效） */
    @ColumnInfo(name = "audio_path")
    val audioPath: String? = null,

    /** 音频时长（秒），仅audio类型有效 */
    @ColumnInfo(name = "audio_duration")
    val audioDuration: Int = 0,

    /** 照片文件路径列表，JSON数组字符串 */
    @ColumnInfo(name = "photo_paths")
    val photoPaths: String? = null,

    /** 情绪/心情：neutral / happy / excited / calm / anxious */
    @ColumnInfo(name = "mood")
    val mood: String = "neutral",

    /** 是否已收藏 */
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    /** 创建时间（毫秒时间戳） */
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    /** 最后修改时间（毫秒时间戳） */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * 灵感记录类型枚举
 */
enum class InspirationType {
    /** 纯文字 */
    TEXT,

    /** 录音 */
    AUDIO,

    /** 拍照 */
    PHOTO;

    companion object {
        fun fromString(value: String): InspirationType {
            return when (value.uppercase()) {
                "AUDIO" -> AUDIO
                "PHOTO" -> PHOTO
                else -> TEXT
            }
        }
    }
}
