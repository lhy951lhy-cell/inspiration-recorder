package com.example.inspirationrecorder.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inspirationrecorder.data.db.InspirationEntity
import com.example.inspirationrecorder.data.db.InspirationType
import com.example.inspirationrecorder.ui.components.InspirationCard
import com.example.inspirationrecorder.viewmodel.InspirationViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: InspirationViewModel,
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToReview: () -> Unit,
    onNavigateToStats: () -> Unit
) {
    val inspirationList by viewModel.filteredInspirations.collectAsState()
    val listState by viewModel.inspirationList.collectAsState()
    val tags by viewModel.allTags.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportedContent by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "灵感记录",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                actions = {
                    // 回顾按钮
                    IconButton(onClick = onNavigateToReview) {
                        Icon(Icons.Filled.Shuffle, contentDescription = "回顾")
                    }
                    // 统计按钮
                    IconButton(onClick = onNavigateToStats) {
                        Icon(Icons.Filled.BarChart, contentDescription = "统计")
                    }
                    // 筛选按钮
                    IconButton(onClick = { showFilterSheet = true }) {
                        BadgedBox(
                            badge = {
                                if (listState.filterType != null ||
                                    listState.filterTag != null ||
                                    listState.showFavoritesOnly
                                ) {
                                    Badge()
                                }
                            }
                        ) {
                            Icon(Icons.Filled.FilterList, contentDescription = "筛选")
                        }
                    }
                    // 导出按钮
                    IconButton(onClick = {
                        scope.launch {
                            exportedContent = withContext(Dispatchers.IO) {
                                viewModel.exportToMarkdown()
                            }
                            showExportDialog = true
                        }
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "导出")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            // 大型FAB — 点击弹出三个子按钮
            var expanded by remember { mutableStateOf(false) }

            Column(horizontalAlignment = Alignment.End) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        SmallFloatingActionButton(
                            onClick = {
                                expanded = false
                                onNavigateToAdd()
                            },
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(Icons.Filled.PhotoCamera, "拍照记录")
                        }
                        SmallFloatingActionButton(
                            onClick = {
                                expanded = false
                                onNavigateToAdd()
                            },
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(Icons.Filled.Mic, "录音记录")
                        }
                    }
                }

                FloatingActionButton(
                    onClick = { expanded = !expanded },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.Add,
                        contentDescription = "新增灵感"
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // 搜索栏
            if (inspirationList.isNotEmpty() || listState.searchQuery.isNotEmpty()) {
                SearchBar(
                    viewModel = viewModel,
                    searchQuery = listState.searchQuery
                )
            }

            // 列表
            if (inspirationList.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = inspirationList,
                        key = { it.id }
                    ) { inspiration ->
                        InspirationCard(
                            inspiration = inspiration,
                            onClick = { onNavigateToDetail(inspiration.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(inspiration) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // 筛选底部菜单
    if (showFilterSheet) {
        FilterSheet(
            tags = tags,
            currentFilter = listState,
            onFilterType = { viewModel.setFilterType(it) },
            onFilterTag = { viewModel.setFilterTag(it) },
            onFilterFavorites = { viewModel.setShowFavoritesOnly(it) },
            onClearFilters = { viewModel.clearFilters() },
            onDismiss = { showFilterSheet = false }
        )
    }

    // 导出对话框
    if (showExportDialog && exportedContent != null) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("导出灵感") },
            text = {
                Text("已生成 Markdown 格式的导出内容。你可以分享到其他应用保存。")
            },
            confirmButton = {
                TextButton(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/markdown"
                        putExtra(Intent.EXTRA_SUBJECT, "灵感记录导出")
                        putExtra(Intent.EXTRA_TEXT, exportedContent)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "分享灵感记录"))
                    showExportDialog = false
                }) {
                    Text("分享")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun SearchBar(
    viewModel: InspirationViewModel,
    searchQuery: String
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = { viewModel.setSearchQuery(it) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("搜索灵感...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "清除")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "💡",
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "还没有灵感记录",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "点击下方 + 按钮开始记录你的灵感吧",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheet(
    tags: List<String>,
    currentFilter: com.example.inspirationrecorder.viewmodel.InspirationListState,
    onFilterType: (InspirationType?) -> Unit,
    onFilterTag: (String?) -> Unit,
    onFilterFavorites: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text("筛选灵感", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            // 类型筛选
            Text("按类型", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = currentFilter.filterType == null,
                    onClick = { onFilterType(null) },
                    label = { Text("全部") }
                )
                FilterChip(
                    selected = currentFilter.filterType == InspirationType.TEXT,
                    onClick = { onFilterType(InspirationType.TEXT) },
                    label = { Text("📝 文字") }
                )
                FilterChip(
                    selected = currentFilter.filterType == InspirationType.AUDIO,
                    onClick = { onFilterType(InspirationType.AUDIO) },
                    label = { Text("🎙️ 录音") }
                )
                FilterChip(
                    selected = currentFilter.filterType == InspirationType.PHOTO,
                    onClick = { onFilterType(InspirationType.PHOTO) },
                    label = { Text("📷 拍照") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 标签筛选
            if (tags.isNotEmpty()) {
                Text("按标签", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tags.take(8).forEach { tag ->
                        FilterChip(
                            selected = currentFilter.filterTag == tag,
                            onClick = {
                                onFilterTag(if (currentFilter.filterTag == tag) null else tag)
                            },
                            label = { Text(tag) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 收藏筛选
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("仅看收藏", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.weight(1f))
                Switch(
                    checked = currentFilter.showFavoritesOnly,
                    onCheckedChange = onFilterFavorites
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 清除按钮
            OutlinedButton(
                onClick = {
                    onClearFilters()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("清除所有筛选")
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
