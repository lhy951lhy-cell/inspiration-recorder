package com.example.inspirationrecorder.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.inspirationrecorder.data.db.InspirationEntity
import com.example.inspirationrecorder.data.db.InspirationType
import com.example.inspirationrecorder.ui.components.getMoodEmoji
import com.example.inspirationrecorder.ui.theme.*
import com.example.inspirationrecorder.viewmodel.InspirationViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    inspirationId: Long,
    viewModel: InspirationViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var inspiration by remember { mutableStateOf<InspirationEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf(false) }
    var editTitle by remember { mutableStateOf("") }
    var editContent by remember { mutableStateOf("") }

    LaunchedEffect(inspirationId) {
        inspiration = viewModel.getInspirationById(inspirationId)
        inspiration?.let {
            editTitle = it.title
            editContent = it.content
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("灵感详情") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (isEditing) {
                        TextButton(onClick = {
                            inspiration?.let {
                                viewModel.updateInspiration(
                                    it.copy(title = editTitle, content = editContent)
                                )
                                inspiration = it.copy(title = editTitle, content = editContent)
                            }
                            isEditing = false
                            Toast.makeText(context, "已更新", Toast.LENGTH_SHORT).show()
                        }) {
                            Text("完成")
                        }
                    } else {
                        inspiration?.let { insp ->
                            IconButton(onClick = { viewModel.toggleFavorite(insp) }) {
                                Icon(
                                    imageVector = if (insp.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "收藏",
                                    tint = if (insp.isFavorite) AudioTypeColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                isEditing = true
                            }) {
                                Icon(Icons.Filled.Edit, contentDescription = "编辑")
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Filled.Delete, contentDescription = "删除")
                            }
                            IconButton(onClick = {
                                val shareText = buildString {
                                    appendLine(insp.title)
                                    appendLine()
                                    if (insp.content.isNotBlank()) appendLine(insp.content)
                                    if (insp.tags.isNotBlank()) appendLine("标签：${insp.tags}")
                                }
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, insp.title)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "分享灵感"))
                            }) {
                                Icon(Icons.Filled.Share, contentDescription = "分享")
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        val insp = inspiration ?: return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 类型卡片
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = getTypeColor(insp.type).copy(alpha = 0.1f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = getTypeColor(insp.type).copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (insp.type) {
                                    InspirationType.TEXT -> Icons.Filled.TextSnippet
                                    InspirationType.AUDIO -> Icons.Filled.Mic
                                    InspirationType.PHOTO -> Icons.Filled.PhotoCamera
                                },
                                contentDescription = null,
                                tint = getTypeColor(insp.type),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = when (insp.type) {
                                InspirationType.TEXT -> "文字记录"
                                InspirationType.AUDIO -> "录音记录"
                                InspirationType.PHOTO -> "照片记录"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = getTypeColor(insp.type)
                        )
                        Text(
                            text = SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.getDefault())
                                .format(Date(insp.createdAt)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 标题
            if (isEditing) {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { Text("标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            } else {
                Text(
                    text = insp.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 心情
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = getMoodEmoji(insp.mood),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (insp.mood) {
                        "happy" -> "开心"
                        "excited" -> "兴奋"
                        "calm" -> "平静"
                        "anxious" -> "焦虑"
                        else -> "一般"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 标签
            if (insp.tags.isNotBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    insp.tags.split(",").filter { it.isNotBlank() }.forEach { tag ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text(tag.trim()) }
                        )
                    }
                }
            }

            // 内容
            if (insp.type == InspirationType.AUDIO && insp.audioDuration > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = AudioTypeColor.copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = AudioTypeColor
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text("录音文件", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "时长：${insp.audioDuration / 60}:${String.format("%02d", insp.audioDuration % 60)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (insp.type == InspirationType.PHOTO && !insp.photoPaths.isNullOrBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    insp.photoPaths.split(",").take(4).forEach { _ ->
                        Card(
                            modifier = Modifier.size(120.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Photo,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 文字内容
            if (insp.content.isNotBlank()) {
                if (isEditing) {
                    OutlinedTextField(
                        value = editContent,
                        onValueChange = { editContent = it },
                        label = { Text("内容") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp),
                        maxLines = 30
                    )
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = insp.content,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // 删除确认对话框
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("删除后无法恢复，确定要删除这条灵感吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteById(inspirationId)
                        showDeleteDialog = false
                        onNavigateBack()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = AudioTypeColor
                    )
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

private fun getTypeColor(type: InspirationType) = when (type) {
    InspirationType.TEXT -> TextTypeColor
    InspirationType.AUDIO -> AudioTypeColor
    InspirationType.PHOTO -> PhotoTypeColor
}
