package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entities.DhikrItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {

    @Query("SELECT * FROM dhikr_items WHERE isVerified = 1 ORDER BY orderIndex ASC, id ASC")
    fun getAllVerified(): Flow<List<DhikrItemEntity>>

    @Query("SELECT * FROM dhikr_items WHERE categoryId = :categoryId AND isVerified = 1 ORDER BY orderIndex ASC, id ASC")
    fun getByCategory(categoryId: String): Flow<List<DhikrItemEntity>>

    @Query("SELECT * FROM dhikr_items WHERE sourceType = 'QURAN' AND isVerified = 1 ORDER BY orderIndex ASC, id ASC")
    fun getQuranDuas(): Flow<List<DhikrItemEntity>>

    @Query("SELECT * FROM dhikr_items WHERE isFavorite = 1 AND isVerified = 1 ORDER BY id DESC")
    fun getFavorites(): Flow<List<DhikrItemEntity>>

    @Query("SELECT * FROM dhikr_items WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DhikrItemEntity?

    @Query("SELECT * FROM dhikr_items WHERE id = :id LIMIT 1")
    fun getByIdFlow(id: Long): Flow<DhikrItemEntity?>

    @Query("""
        SELECT * FROM dhikr_items 
        WHERE isVerified = 1 AND (
            title LIKE '%' || :query || '%' OR 
            arabicText LIKE '%' || :query || '%' OR 
            sourceName LIKE '%' || :query || '%' OR 
            tags LIKE '%' || :query || '%' OR
            meaning LIKE '%' || :query || '%' OR
            quranSurah LIKE '%' || :query || '%'
        )
        ORDER BY orderIndex ASC
    """)
    fun searchDhikr(query: String): Flow<List<DhikrItemEntity>>

    @Query("""
        SELECT * FROM dhikr_items 
        WHERE isVerified = 1 AND (
            title LIKE '%' || :query || '%' OR 
            arabicText LIKE '%' || :query || '%' OR 
            sourceName LIKE '%' || :query || '%' OR 
            benefit LIKE '%' || :query || '%' OR
            tags LIKE '%' || :query || '%'
        )
        LIMIT 10
    """)
    suspend fun searchForRag(query: String): List<DhikrItemEntity>

    @Query("UPDATE dhikr_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DhikrItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(items: List<DhikrItemEntity>)

    @Query("SELECT COUNT(*) FROM dhikr_items")
    suspend fun getCount(): Int

    @Query("SELECT * FROM dhikr_items WHERE isVerified = 1 ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomDhikr(): DhikrItemEntity?
}
