package com.example.inspirationrecorder.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InspirationDao {

    /** 获取所有灵感，按创建时间倒序 */
    @Query("SELECT * FROM inspirations ORDER BY created_at DESC")
    fun getAllInspirations(): Flow<List<InspirationEntity>>

    /** 按类型筛选 */
    @Query("SELECT * FROM inspirations WHERE type = :type ORDER BY created_at DESC")
    fun getInspirationsByType(type: InspirationType): Flow<List<InspirationEntity>>

    /** 获取收藏的灵感 */
    @Query("SELECT * FROM inspirations WHERE is_favorite = 1 ORDER BY created_at DESC")
    fun getFavoriteInspirations(): Flow<List<InspirationEntity>>

    /** 按标签搜索 */
    @Query("SELECT * FROM inspirations WHERE tags LIKE '%' || :tag || '%' ORDER BY created_at DESC")
    fun getInspirationsByTag(tag: String): Flow<List<InspirationEntity>>

    /** 全文搜索（标题和内容） */
    @Query("SELECT * FROM inspirations WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY created_at DESC")
    fun searchInspirations(query: String): Flow<List<InspirationEntity>>

    /** 按ID获取单个灵感 */
    @Query("SELECT * FROM inspirations WHERE id = :id")
    suspend fun getInspirationById(id: Long): InspirationEntity?

    /** 随机获取灵感 */
    @Query("SELECT * FROM inspirations ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomInspiration(): InspirationEntity?

    /** 获取所有标签 */
    @Query("SELECT DISTINCT tags FROM inspirations WHERE tags != ''")
    suspend fun getAllTags(): List<String>

    /** 按情绪筛选 */
    @Query("SELECT * FROM inspirations WHERE mood = :mood ORDER BY created_at DESC")
    fun getInspirationsByMood(mood: String): Flow<List<InspirationEntity>>

    /** 插入灵感 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInspiration(inspiration: InspirationEntity): Long

    /** 更新灵感 */
    @Update
    suspend fun updateInspiration(inspiration: InspirationEntity)

    /** 删除灵感 */
    @Delete
    suspend fun deleteInspiration(inspiration: InspirationEntity)

    /** 按ID删除 */
    @Query("DELETE FROM inspirations WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** 获取灵感总数 */
    @Query("SELECT COUNT(*) FROM inspirations")
    suspend fun getCount(): Int

    /** 获取各类型数量统计 */
    @Query("SELECT type, COUNT(*) as count FROM inspirations GROUP BY type")
    suspend fun getTypeStats(): List<TypeCount>

    /** 按月份统计 */
    @Query("""
        SELECT strftime('%Y-%m', datetime(created_at / 1000, 'unixepoch', 'localtime')) as month, 
               COUNT(*) as count 
        FROM inspirations 
        GROUP BY month 
        ORDER BY month DESC
    """)
    suspend fun getMonthlyStats(): List<MonthlyCount>

    data class TypeCount(
        val type: InspirationType,
        val count: Int
    )

    data class MonthlyCount(
        val month: String,
        val count: Int
    )
}
