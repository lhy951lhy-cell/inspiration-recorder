package com.example.inspirationrecorder.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inspirationrecorder.InspirationApp
import com.example.inspirationrecorder.data.db.InspirationDao
import com.example.inspirationrecorder.data.db.InspirationEntity
import com.example.inspirationrecorder.data.db.InspirationType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class InspirationListState(
    val inspirations: List<InspirationEntity> = emptyList(),
    val isLoading: Boolean = false,
    val filterType: InspirationType? = null,
    val filterTag: String? = null,
    val filterMood: String? = null,
    val searchQuery: String = "",
    val isFavoriteFilter: Boolean = false,
    val showFavoritesOnly: Boolean = false
)

class InspirationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as InspirationApp).repository

    private val _filterType = MutableStateFlow<InspirationType?>(null)
    private val _filterTag = MutableStateFlow<String?>(null)
    private val _filterMood = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _showFavoritesOnly = MutableStateFlow(false)

    val allTags: StateFlow<List<String>> = flow {
        emit(repository.getAllTags())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inspirationList: StateFlow<InspirationListState> = combine(
        _filterType, _filterTag, _filterMood, _searchQuery, _showFavoritesOnly
    ) { type, tag, mood, query, favorites ->
        InspirationListState(
            filterType = type,
            filterTag = tag,
            filterMood = mood,
            searchQuery = query,
            showFavoritesOnly = favorites
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        InspirationListState()
    )

    val filteredInspirations: StateFlow<List<InspirationEntity>> = combine(
        inspirationList,
        repository.getAllInspirations()
    ) { state, all ->
        var result = all
        if (state.showFavoritesOnly) {
            result = result.filter { it.isFavorite }
        }
        state.filterType?.let { type ->
            result = result.filter { it.type == type }
        }
        state.filterTag?.let { tag ->
            result = result.filter { it.tags.contains(tag, ignoreCase = true) }
        }
        state.filterMood?.let { mood ->
            result = result.filter { it.mood == mood }
        }
        if (state.searchQuery.isNotBlank()) {
            val q = state.searchQuery.lowercase()
            result = result.filter {
                it.title.lowercase().contains(q) || it.content.lowercase().contains(q)
            }
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------- 搜索 & 筛选 ----------

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: InspirationType?) {
        _filterType.value = type
    }

    fun setFilterTag(tag: String?) {
        _filterTag.value = tag
    }

    fun setFilterMood(mood: String?) {
        _filterMood.value = mood
    }

    fun setShowFavoritesOnly(show: Boolean) {
        _showFavoritesOnly.value = show
    }

    fun clearFilters() {
        _filterType.value = null
        _filterTag.value = null
        _filterMood.value = null
        _searchQuery.value = ""
        _showFavoritesOnly.value = false
    }

    // ---------- CRUD ----------

    fun saveInspiration(
        title: String,
        content: String = "",
        type: InspirationType = InspirationType.TEXT,
        tags: String = "",
        audioPath: String? = null,
        audioDuration: Int = 0,
        photoPaths: String? = null,
        mood: String = "neutral"
    ) {
        viewModelScope.launch {
            val entity = InspirationEntity(
                title = title,
                content = content,
                type = type,
                tags = tags,
                audioPath = audioPath,
                audioDuration = audioDuration,
                photoPaths = photoPaths,
                mood = mood
            )
            repository.insert(entity)
        }
    }

    fun updateInspiration(entity: InspirationEntity) {
        viewModelScope.launch {
            repository.update(entity.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun toggleFavorite(entity: InspirationEntity) {
        viewModelScope.launch {
            repository.update(entity.copy(isFavorite = !entity.isFavorite))
        }
    }

    fun deleteInspiration(entity: InspirationEntity) {
        viewModelScope.launch {
            repository.delete(entity)
        }
    }

    fun deleteById(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    suspend fun getInspirationById(id: Long): InspirationEntity? {
        return repository.getInspirationById(id)
    }

    // ---------- 回顾 ----------

    suspend fun getRandomInspiration(): InspirationEntity? {
        return repository.getRandomInspiration()
    }

    // ---------- 统计 ----------

    suspend fun getStats(): Triple<Int, List<InspirationDao.TypeCount>, List<InspirationDao.MonthlyCount>> {
        val count = repository.getCount()
        val typeStats = repository.getTypeStats()
        val monthlyStats = repository.getMonthlyStats()
        return Triple(count, typeStats, monthlyStats)
    }

    // ---------- 导出 ----------

    suspend fun exportToMarkdown(): String {
        val all = mutableListOf<InspirationEntity>()
        repository.getAllInspirations().collect { all.addAll(it) }
        if (all.isEmpty()) return "# 灵感记录\n\n暂无记录"

        val sb = StringBuilder()
        sb.appendLine("# 灵感记录")
        sb.appendLine()
        sb.appendLine("> 导出时间：${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}")
        sb.appendLine("> 共 ${all.size} 条记录")
        sb.appendLine()
        sb.appendLine("---")
        sb.appendLine()

        for (item in all) {
            val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(item.createdAt))
            val typeEmoji = when (item.type) {
                InspirationType.TEXT -> "📝"
                InspirationType.AUDIO -> "🎙️"
                InspirationType.PHOTO -> "📷"
            }
            sb.appendLine("## $typeEmoji ${item.title}")
            sb.appendLine()
            sb.appendLine("- **时间**：$date")
            sb.appendLine("- **类型**：${item.type.name}")
            if (item.tags.isNotBlank()) {
                sb.appendLine("- **标签**：${item.tags}")
            }
            sb.appendLine("- **心情**：${moodToEmoji(item.mood)} ${item.mood}")
            if (item.content.isNotBlank()) {
                sb.appendLine()
                sb.appendLine(item.content)
            }
            if (item.audioDuration > 0) {
                sb.appendLine()
                sb.appendLine("> 录音时长：${item.audioDuration}秒")
            }
            if (!item.photoPaths.isNullOrBlank()) {
                sb.appendLine()
                sb.appendLine("> 包含照片附件")
            }
            sb.appendLine()
            sb.appendLine("---")
            sb.appendLine()
        }
        return sb.toString()
    }

    private fun moodToEmoji(mood: String): String = when (mood) {
        "happy" -> "😊"
        "excited" -> "🤩"
        "calm" -> "😌"
        "anxious" -> "😰"
        else -> "😐"
    }
}
