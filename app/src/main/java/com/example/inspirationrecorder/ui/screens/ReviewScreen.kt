package com.example.inspirationrecorder.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inspirationrecorder.data.db.InspirationEntity
import com.example.inspirationrecorder.data.db.InspirationType
import com.example.inspirationrecorder.ui.components.getMoodEmoji
import com.example.inspirationrecorder.ui.theme.*
import com.example.inspirationrecorder.viewmodel.InspirationViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    viewModel: InspirationViewModel,
    onNavigateBack: () -> Unit
) {
    var inspiration by remember { mutableStateOf<InspirationEntity?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        inspiration = viewModel.getRandomInspiration()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("灵感回顾") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (inspiration == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "📭",
                        style = MaterialTheme.typography.displayLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "没有灵感可以回顾",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "先记录一些灵感再回来看看吧",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val insp = inspiration!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 类型图标
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = getTypeColor(insp.type).copy(alpha = 0.15f),
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (insp.type) {
                                InspirationType.TEXT -> Icons.Filled.TextSnippet
                                InspirationType.AUDIO -> Icons.Filled.Mic
                                InspirationType.PHOTO -> Icons.Filled.PhotoCamera
                            },
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = getTypeColor(insp.type)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 时间
                Text(
                    text = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
                        .format(Date(insp.createdAt)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 心情
                Text(
                    text = getMoodEmoji(insp.mood),
                    style = MaterialTheme.typography.displayLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 标题
                Text(
                    text = insp.title,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 内容
                if (insp.content.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(
                            text = insp.content,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 标签
                if (insp.tags.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        insp.tags.split(",").filter { it.isNotBlank() }.forEach { tag ->
                            SuggestionChip(
                                onClick = {},
                                label = { Text(tag.trim()) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // 按钮组
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                inspiration = viewModel.getRandomInspiration()
                                isLoading = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("换一条")
                    }

                    Button(
                        onClick = {
                            viewModel.toggleFavorite(insp)
                            inspiration = insp.copy(isFavorite = !insp.isFavorite)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (insp.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (insp.isFavorite) "已收藏" else "收藏")
                    }
                }
            }
        }
    }
}

private fun getTypeColor(type: InspirationType) = when (type) {
    InspirationType.TEXT -> TextTypeColor
    InspirationType.AUDIO -> AudioTypeColor
    InspirationType.PHOTO -> PhotoTypeColor
}
