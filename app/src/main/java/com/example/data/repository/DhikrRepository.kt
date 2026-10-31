package com.example.data.repository

import com.example.data.local.dao.DhikrDao
import com.example.data.local.dao.ProgressDao
import com.example.data.local.entities.DailyCounterEntity
import com.example.data.local.entities.UserDailyRecordEntity
import com.example.domain.model.DhikrCategory
import com.example.domain.model.DhikrItem
import com.example.domain.model.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DhikrRepository(
    private val dhikrDao: DhikrDao,
    private val progressDao: ProgressDao
) {

    fun getTodayString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun getAllVerifiedDhikr(): Flow<List<DhikrItem>> {
        val today = getTodayString()
        return combine(
            dhikrDao.getAllVerified(),
            progressDao.getDailyCountersFlow(today)
        ) { entities, counters ->
            val counterMap = counters.associateBy { it.dhikrId }
            entities.map { entity ->
                val current = counterMap[entity.id]?.currentCount ?: 0
                entity.toDomainModel(completedCount = current)
            }
        }
    }

    fun getDhikrByCategory(categoryId: String): Flow<List<DhikrItem>> {
        val today = getTodayString()
        return combine(
            dhikrDao.getByCategory(categoryId),
            progressDao.getDailyCountersFlow(today)
        ) { entities, counters ->
            val counterMap = counters.associateBy { it.dhikrId }
            entities.map { entity ->
                val current = counterMap[entity.id]?.currentCount ?: 0
                entity.toDomainModel(completedCount = current)
            }
        }
    }

    fun getQuranDuas(): Flow<List<DhikrItem>> {
        val today = getTodayString()
        return combine(
            dhikrDao.getQuranDuas(),
            progressDao.getDailyCountersFlow(today)
        ) { entities, counters ->
            val counterMap = counters.associateBy { it.dhikrId }
            entities.map { entity ->
                val current = counterMap[entity.id]?.currentCount ?: 0
                entity.toDomainModel(completedCount = current)
            }
        }
    }

    fun getFavoriteDhikr(): Flow<List<DhikrItem>> {
        val today = getTodayString()
        return combine(
            dhikrDao.getFavorites(),
            progressDao.getDailyCountersFlow(today)
        ) { entities, counters ->
            val counterMap = counters.associateBy { it.dhikrId }
            entities.map { entity ->
                val current = counterMap[entity.id]?.currentCount ?: 0
                entity.toDomainModel(completedCount = current)
            }
        }
    }

    fun getDhikrById(id: Long): Flow<DhikrItem?> {
        val today = getTodayString()
        return combine(
            dhikrDao.getByIdFlow(id),
            progressDao.getDailyCounterFlow(today, id)
        ) { entity, counter ->
            entity?.toDomainModel(completedCount = counter?.currentCount ?: 0)
        }
    }

    fun searchDhikr(query: String): Flow<List<DhikrItem>> {
        val today = getTodayString()
        return combine(
            dhikrDao.searchDhikr(query),
            progressDao.getDailyCountersFlow(today)
        ) { entities, counters ->
            val counterMap = counters.associateBy { it.dhikrId }
            entities.map { entity ->
                val current = counterMap[entity.id]?.currentCount ?: 0
                entity.toDomainModel(completedCount = current)
            }
        }
    }

    suspend fun searchForRag(query: String): List<DhikrItem> {
        return dhikrDao.searchForRag(query).map { it.toDomainModel() }
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        dhikrDao.setFavorite(id, isFavorite)
    }

    suspend fun incrementCounter(dhikrId: Long, targetRepeat: Int) {
        val today = getTodayString()
        val existing = progressDao.getDailyCounter(today, dhikrId)
        val currentCount = (existing?.currentCount ?: 0) + 1
        val isCompleted = currentCount >= targetRepeat

        progressDao.upsertCounter(
            DailyCounterEntity(
                dateString = today,
                dhikrId = dhikrId,
                currentCount = currentCount,
                isCompleted = isCompleted
            )
        )

        // Update daily record summary
        val record = progressDao.getUserRecord(today) ?: UserDailyRecordEntity(dateString = today)
        progressDao.upsertUserRecord(
            record.copy(
                totalCount = record.totalCount + 1
            )
        )
    }

    suspend fun resetCounter(dhikrId: Long) {
        val today = getTodayString()
        progressDao.resetCounter(today, dhikrId)
    }

    suspend fun getRandomDhikr(): DhikrItem? {
        return dhikrDao.getRandomDhikr()?.toDomainModel()
    }

    fun getUserStats(): Flow<UserStats> {
        return combine(
            progressDao.getTotalRecitationsFlow(),
            progressDao.getActiveDaysCountFlow(),
            dhikrDao.getFavorites()
        ) { total, activeDays, favorites ->
            UserStats(
                totalRecitations = total ?: 0,
                activeDaysCount = maxOf(1, activeDays),
                streakDays = maxOf(1, activeDays),
                favoritesCount = favorites.size
            )
        }
    }
}
