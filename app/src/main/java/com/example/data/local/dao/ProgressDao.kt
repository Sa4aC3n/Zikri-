package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entities.DailyCounterEntity
import com.example.data.local.entities.UserDailyRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM daily_counters WHERE dateString = :dateString")
    fun getDailyCountersFlow(dateString: String): Flow<List<DailyCounterEntity>>

    @Query("SELECT * FROM daily_counters WHERE dateString = :dateString AND dhikrId = :dhikrId LIMIT 1")
    suspend fun getDailyCounter(dateString: String, dhikrId: Long): DailyCounterEntity?

    @Query("SELECT * FROM daily_counters WHERE dateString = :dateString AND dhikrId = :dhikrId LIMIT 1")
    fun getDailyCounterFlow(dateString: String, dhikrId: Long): Flow<DailyCounterEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCounter(counter: DailyCounterEntity)

    @Query("DELETE FROM daily_counters WHERE dateString = :dateString AND dhikrId = :dhikrId")
    suspend fun resetCounter(dateString: String, dhikrId: Long)

    @Query("SELECT * FROM user_daily_records WHERE dateString = :dateString LIMIT 1")
    fun getUserRecordFlow(dateString: String): Flow<UserDailyRecordEntity?>

    @Query("SELECT * FROM user_daily_records WHERE dateString = :dateString LIMIT 1")
    suspend fun getUserRecord(dateString: String): UserDailyRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserRecord(record: UserDailyRecordEntity)

    @Query("SELECT SUM(totalCount) FROM user_daily_records")
    fun getTotalRecitationsFlow(): Flow<Int?>

    @Query("SELECT COUNT(*) FROM user_daily_records WHERE totalCount > 0")
    fun getActiveDaysCountFlow(): Flow<Int>

    @Query("SELECT * FROM user_daily_records ORDER BY dateString DESC LIMIT 30")
    fun getRecentDailyRecordsFlow(): Flow<List<UserDailyRecordEntity>>
}
