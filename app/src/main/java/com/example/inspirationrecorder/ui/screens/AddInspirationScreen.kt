package com.example.inspirationrecorder.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.inspirationrecorder.data.db.InspirationType
import com.example.inspirationrecorder.ui.theme.*
import com.example.inspirationrecorder.viewmodel.InspirationViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInspirationScreen(
    viewModel: InspirationViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var tagInput by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(listOf<String>()) }
    var selectedMood by remember { mutableStateOf("neutral") }
    var selectedType by remember { mutableStateOf(InspirationType.TEXT) }

    // 录音状态
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableStateOf(0) }
    var audioFilePath by remember { mutableStateOf<String?>(null) }
    var audioDuration by remember { mutableStateOf(0) }

    // 拍照状态
    var capturedPhotoPaths by remember { mutableStateOf(listOf<String>()) }

    // 权限请求
    var showPermissionDialog by remember { mutableStateOf(false) }
    var pendingPermission by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && audioFilePath != null) {
            // 实际上是photo
        }
    }

    val photoUri = remember { mutableStateOf<Uri?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            takePhoto(context) { uri ->
                photoUri.value = uri
                uri?.let {
                    val path = getRealPathFromUri(context, it)
                    if (path != null) {
                        capturedPhotoPaths = capturedPhotoPaths + path
                        selectedType = InspirationType.PHOTO
                    }
                }
            }
        } else {
            Toast.makeText(context, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show()
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // 开始录音的逻辑由AudioRecorder处理
            Toast.makeText(context, "录音功能需要配合原生API使用", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("新增灵感") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isBlank()) {
                                Toast.makeText(context, "请输入灵感标题", Toast.LENGTH_SHORT).show()
                                return@TextButton
                            }
                            val tagsStr = tags.joinToString(",")
                            viewModel.saveInspiration(
                                title = title.trim(),
                                content = content.trim(),
                                type = selectedType,
                                tags = tagsStr,
                                audioPath = audioFilePath,
                                audioDuration = audioDuration,
                                photoPaths = if (capturedPhotoPaths.isNotEmpty())
                                    capturedPhotoPaths.joinToString(",") else null,
                                mood = selectedMood
                            )
                            Toast.makeText(context, "灵感已保存！", Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("保存", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 记录类型选择
            TypeSelector(
                selectedType = selectedType,
                onTypeSelected = { selectedType = it }
            )

            // 标题输入
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("灵感标题 *") },
                placeholder = { Text("给你的灵感起个名字...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // 内容输入（文字模式）
            AnimatedVisibility(visible = selectedType == InspirationType.TEXT) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("详细内容") },
                    placeholder = { Text("展开说说你的想法...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp),
                    maxLines = 20,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 录音区域
            AnimatedVisibility(visible = selectedType == InspirationType.AUDIO) {
                AudioRecordSection(
                    isRecording = isRecording,
                    recordingSeconds = recordingSeconds,
                    hasRecording = audioFilePath != null,
                    audioDuration = audioDuration,
                    onStartRecord = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                            == PackageManager.PERMISSION_GRANTED
                        ) {
                            isRecording = true
                            // 录音计时
                            scope.launch {
                                while (isRecording) {
                                    delay(1000)
                                    recordingSeconds++
                                }
                            }
                        } else {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onStopRecord = {
                        isRecording = false
                        audioDuration = recordingSeconds
                        audioFilePath = "recording_${System.currentTimeMillis()}.m4a"
                    }
                )
            }

            // 拍照区域
            AnimatedVisibility(visible = selectedType == InspirationType.PHOTO) {
                PhotoSection(
                    photoPaths = capturedPhotoPaths,
                    onTakePhoto = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                            == PackageManager.PERMISSION_GRANTED
                        ) {
                            takePhoto(context) { uri ->
                                uri?.let {
                                    val path = getRealPathFromUri(context, it)
                                    if (path != null) {
                                        capturedPhotoPaths = capturedPhotoPaths + path
                                    }
                                }
                            }
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onRemovePhoto = { index ->
                        capturedPhotoPaths = capturedPhotoPaths.toMutableList().also {
                            it.removeAt(index)
                        }
                    }
                )
            }

            // 内容输入（录音/拍照模式下也可以补充文字）
            if (selectedType != InspirationType.TEXT) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("补充文字（可选）") },
                    placeholder = { Text("补充描述你的灵感...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp),
                    maxLines = 10,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // 标签输入
            TagInputSection(
                tagInput = tagInput,
                tags = tags,
                onTagInputChange = { tagInput = it },
                onAddTag = {
                    val newTag = tagInput.trim()
                    if (newTag.isNotBlank() && !tags.contains(newTag)) {
                        tags = tags + newTag
                        tagInput = ""
                    }
                },
                onRemoveTag = { tag ->
                    tags = tags - tag
                }
            )

            // 心情选择
            MoodSelector(
                selectedMood = selectedMood,
                onMoodSelected = { selectedMood = it }
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TypeSelector(
    selectedType: InspirationType,
    onTypeSelected: (InspirationType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TypeButton(
            icon = Icons.Filled.TextSnippet,
            label = "文字",
            color = TextTypeColor,
            isSelected = selectedType == InspirationType.TEXT,
            onClick = { onTypeSelected(InspirationType.TEXT) }
        )
        TypeButton(
            icon = Icons.Filled.Mic,
            label = "录音",
            color = AudioTypeColor,
            isSelected = selectedType == InspirationType.AUDIO,
            onClick = { onTypeSelected(InspirationType.AUDIO) }
        )
        TypeButton(
            icon = Icons.Filled.PhotoCamera,
            label = "拍照",
            color = PhotoTypeColor,
            isSelected = selectedType == InspirationType.PHOTO,
            onClick = { onTypeSelected(InspirationType.PHOTO) }
        )
    }
}

@Composable
private fun TypeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
    val borderColor = if (isSelected) color else Color.Transparent

    Surface(
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AudioRecordSection(
    isRecording: Boolean,
    recordingSeconds: Int,
    hasRecording: Boolean,
    audioDuration: Int,
    onStartRecord: () -> Unit,
    onStopRecord: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isRecording)
                AudioTypeColor.copy(alpha = 0.1f)
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasRecording && !isRecording) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = AudioTypeColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "录制完成 · ${formatDuration(audioDuration)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = onStartRecord) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("重新录制")
                }
            } else if (isRecording) {
                // 录音动画
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(AudioTypeColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = AudioTypeColor
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "正在录制... ${formatDuration(recordingSeconds)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AudioTypeColor
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStopRecord,
                    colors = ButtonDefaults.buttonColors(containerColor = AudioTypeColor)
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("停止录制")
                }
            } else {
                Icon(
                    Icons.Filled.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "点击下方按钮开始录音",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStartRecord,
                    colors = ButtonDefaults.buttonColors(containerColor = AudioTypeColor)
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("开始录音")
                }
            }
        }
    }
}

@Composable
private fun PhotoSection(
    photoPaths: List<String>,
    onTakePhoto: () -> Unit,
    onRemovePhoto: (Int) -> Unit
) {
    Column {
        // 已拍摄的照片预览
        if (photoPaths.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photoPaths.take(3).forEachIndexed { index, _ ->
                    Card(
                        modifier = Modifier
                            .size(100.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Filled.Photo,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "照片${index + 1}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            IconButton(
                                onClick = { onRemovePhoto(index) },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "删除",
                                    modifier = Modifier.size(16.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 拍照按钮
        OutlinedButton(
            onClick = onTakePhoto,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Filled.AddAPhoto, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (photoPaths.isEmpty()) "拍照" else "再拍一张")
        }
    }
}

@Composable
private fun TagInputSection(
    tagInput: String,
    tags: List<String>,
    onTagInputChange: (String) -> Unit,
    onAddTag: () -> Unit,
    onRemoveTag: (String) -> Unit
) {
    Column {
        Text("标签", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        // 已添加的标签
        if (tags.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    InputChip(
                        selected = true,
                        onClick = { onRemoveTag(tag) },
                        label = { Text(tag) },
                        trailingIcon = {
                            Icon(Icons.Filled.Close, contentDescription = "删除", modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = tagInput,
                onValueChange = onTagInputChange,
                placeholder = { Text("输入标签名称") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onAddTag,
                enabled = tagInput.isNotBlank()
            ) {
                Text("添加")
            }
        }
    }
}

@Composable
private fun MoodSelector(
    selectedMood: String,
    onMoodSelected: (String) -> Unit
) {
    val moods = listOf(
        "neutral" to "😐 一般",
        "happy" to "😊 开心",
        "excited" to "🤩 兴奋",
        "calm" to "😌 平静",
        "anxious" to "😰 焦虑"
    )

    Column {
        Text("心情", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            moods.forEach { (mood, label) ->
                FilterChip(
                    selected = selectedMood == mood,
                    onClick = { onMoodSelected(mood) },
                    label = { Text(label) }
                )
            }
        }
    }
}

private fun formatDuration(seconds: Int): String {
    val min = seconds / 60
    val sec = seconds % 60
    return "%d:%02d".format(min, sec)
}

private fun takePhoto(context: android.content.Context, onResult: (Uri?) -> Unit) {
    try {
        val photoFile = File(
            context.externalCacheDir,
            "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.jpg"
        )
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
        onResult(uri)
    } catch (e: Exception) {
        Toast.makeText(context, "拍照失败: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun getRealPathFromUri(context: android.content.Context, uri: Uri): String? {
    return uri.path ?: uri.toString()
}
