package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.PrepopulatedData
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RoomDatabaseSeedTest {

    private lateinit var database: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `insertMissing appends new book items without overwriting existing favorites`() = runBlocking {
        val allItems = PrepopulatedData.getInitialDhikrItems()
        val legacySubset = allItems.take(119)
        val dao = database.dhikrDao()

        dao.insertAll(legacySubset)
        dao.setFavorite(1L, true)
        dao.setFavorite(5L, true)

        assertEquals(119, dao.getCount())

        // Simulate AppDatabase.onOpen upgrade path appending newly added Dua books items
        dao.insertMissing(allItems)

        assertEquals(allItems.size, dao.getCount())
        assertTrue("Existing favorite id=1 must be preserved", dao.getById(1L)?.isFavorite == true)
        assertTrue("Existing favorite id=5 must be preserved", dao.getById(5L)?.isFavorite == true)

        // Verify RAG search matches newly indexed Dua book items (including sourceName/benefit)
        val arafahMatches = dao.searchForRag("عرفة")
        assertTrue("RAG search should find Arafah book duas", arafahMatches.isNotEmpty())

        val alQadrMatches = dao.searchForRag("العفو")
        assertTrue("RAG search should find Laylat al-Qadr dua", alQadrMatches.isNotEmpty())
    }
}
