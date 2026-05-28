package com.example.inspirationrecorder.data.repository

import com.example.inspirationrecorder.data.db.InspirationDao
import com.example.inspirationrecorder.data.db.InspirationEntity
import com.example.inspirationrecorder.data.db.InspirationType
import kotlinx.coroutines.flow.Flow

class InspirationRepository(private val dao: InspirationDao) {

    fun getAllInspirations(): Flow<List<InspirationEntity>> = dao.getAllInspirations()

    fun getInspirationsByType(type: InspirationType): Flow<List<InspirationEntity>> =
        dao.getInspirationsByType(type)

    fun getFavoriteInspirations(): Flow<List<InspirationEntity>> =
        dao.getFavoriteInspirations()

    fun getInspirationsByTag(tag: String): Flow<List<InspirationEntity>> =
        dao.getInspirationsByTag(tag)

    fun searchInspirations(query: String): Flow<List<InspirationEntity>> =
        dao.searchInspirations(query)

    fun getInspirationsByMood(mood: String): Flow<List<InspirationEntity>> =
        dao.getInspirationsByMood(mood)

    suspend fun getInspirationById(id: Long): InspirationEntity? =
        dao.getInspirationById(id)

    suspend fun getRandomInspiration(): InspirationEntity? =
        dao.getRandomInspiration()

    suspend fun getAllTags(): List<String> {
        val rawTags = dao.getAllTags()
        val tagSet = mutableSetOf<String>()
        for (tagsStr in rawTags) {
            if (tagsStr.isNotBlank()) {
                tagsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach {
                    tagSet.add(it)
                }
            }
        }
        return tagSet.toList().sorted()
    }

    suspend fun insert(inspiration: InspirationEntity): Long =
        dao.insertInspiration(inspiration)

    suspend fun update(inspiration: InspirationEntity) =
        dao.updateInspiration(inspiration)

    suspend fun delete(inspiration: InspirationEntity) =
        dao.deleteInspiration(inspiration)

    suspend fun deleteById(id: Long) =
        dao.deleteById(id)

    suspend fun getCount(): Int = dao.getCount()

    suspend fun getTypeStats(): List<InspirationDao.TypeCount> = dao.getTypeStats()

    suspend fun getMonthlyStats(): List<InspirationDao.MonthlyCount> = dao.getMonthlyStats()
}
