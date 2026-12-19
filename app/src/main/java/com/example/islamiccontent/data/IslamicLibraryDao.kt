package com.example.islamiccontent.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface IslamicLibraryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(items: List<IslamicLibraryItemEntity>)

    @Upsert
    suspend fun upsertItem(item: IslamicLibraryItemEntity)

    /**
     * Strictly returns ONLY VERIFIED_APPROVED items for public display & notification distribution.
     */
    @Query("SELECT * FROM islamic_library_items WHERE reviewStatus = 'VERIFIED_APPROVED' ORDER BY id ASC")
    fun observeApprovedItems(): Flow<List<IslamicLibraryItemEntity>>

    @Query("SELECT * FROM islamic_library_items WHERE reviewStatus = 'VERIFIED_APPROVED' ORDER BY id ASC")
    suspend fun getApprovedItems(): List<IslamicLibraryItemEntity>

    @Query("SELECT * FROM islamic_library_items WHERE id = :id AND reviewStatus = 'VERIFIED_APPROVED' LIMIT 1")
    suspend fun getById(id: String): IslamicLibraryItemEntity?

    @Query("SELECT * FROM islamic_library_items WHERE id = :id AND reviewStatus = 'VERIFIED_APPROVED' LIMIT 1")
    fun observeById(id: String): Flow<IslamicLibraryItemEntity?>

    /** Internal audit query only — never used by UI or notification distribution. */
    @Query("SELECT * FROM islamic_library_items WHERE id = :id LIMIT 1")
    suspend fun getRawByIdForAudit(id: String): IslamicLibraryItemEntity?

    @Query("UPDATE islamic_library_items SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("SELECT COUNT(*) FROM islamic_library_items WHERE reviewStatus = 'VERIFIED_APPROVED'")
    suspend fun countApproved(): Int
}
