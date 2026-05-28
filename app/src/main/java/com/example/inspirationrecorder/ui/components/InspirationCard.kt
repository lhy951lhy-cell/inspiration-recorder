package com.example.inspirationrecorder.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.inspirationrecorder.data.db.InspirationEntity
import com.example.inspirationrecorder.data.db.InspirationType
import com.example.inspirationrecorder.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun InspirationCard(
    inspiration: InspirationEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 顶部：类型图标 + 标题 + 收藏按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 类型图标
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = getTypeColor(inspiration.type).copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getTypeIcon(inspiration.type),
                            contentDescription = inspiration.type.name,
                            tint = getTypeColor(inspiration.type),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = inspiration.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (inspiration.content.isNotBlank()) {
                        Text(
                            text = inspiration.content,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = when (inspiration.type) {
                                InspirationType.AUDIO -> "录音 ${inspiration.audioDuration}秒"
                                InspirationType.PHOTO -> "照片记录"
                                InspirationType.TEXT -> "纯文字记录"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 收藏按钮
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (inspiration.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "收藏",
                        tint = if (inspiration.isFavorite) Color(0xFFFF6B6B) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 底部：标签 + 时间 + 心情
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 标签
                    if (inspiration.tags.isNotBlank()) {
                        val tagList = inspiration.tags.split(",").filter { it.isNotBlank() }
                        tagList.take(3).forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text(
                                    text = tag.trim(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (tagList.size > 3) {
                            Text(
                                text = "+${tagList.size - 3}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // 心情
                    Text(
                        text = getMoodEmoji(inspiration.mood),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // 时间
                    Text(
                        text = formatTime(inspiration.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun getTypeIcon(type: InspirationType) = when (type) {
    InspirationType.TEXT -> Icons.Filled.TextSnippet
    InspirationType.AUDIO -> Icons.Filled.Mic
    InspirationType.PHOTO -> Icons.Filled.PhotoCamera
}

private fun getTypeColor(type: InspirationType) = when (type) {
    InspirationType.TEXT -> TextTypeColor
    InspirationType.AUDIO -> AudioTypeColor
    InspirationType.PHOTO -> PhotoTypeColor
}

fun getMoodEmoji(mood: String): String = when (mood) {
    "happy" -> "😊"
    "excited" -> "🤩"
    "calm" -> "😌"
    "anxious" -> "😰"
    else -> "😐"
}

private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    return when {
        diff < 60_000 -> "刚刚"
        diff < 3_600_000 -> "${diff / 60_000}分钟前"
        diff < 86_400_000 -> "${diff / 3_600_000}小时前"
        diff < 172_800_000 -> "昨天"
        else -> sdf.format(Date(timestamp))
    }
}
