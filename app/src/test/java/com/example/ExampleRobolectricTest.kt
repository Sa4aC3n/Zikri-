package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PrepopulatedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ذِكري", appName)
    }

    @Test
    fun `prepopulated data contains authentic dhikr and categories`() {
        val items = PrepopulatedData.getInitialDhikrItems()
        assertTrue(items.isNotEmpty())
        assertTrue(PrepopulatedData.categories.isNotEmpty())

        val morningItems = items.filter { it.categoryId == "morning" }
        assertTrue(morningItems.isNotEmpty())
    }

    @Test
    fun `launcher icons and primary app logo resources resolve cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val launcher = context.getDrawable(R.mipmap.ic_launcher)
        val launcherRound = context.getDrawable(R.mipmap.ic_launcher_round)
        val appLogo = context.getDrawable(R.drawable.app_logo)
        val adaptiveBg = context.getDrawable(R.drawable.ic_launcher_bg)
        val adaptiveFg = context.getDrawable(R.drawable.ic_launcher_fg)

        org.junit.Assert.assertNotNull(launcher)
        org.junit.Assert.assertNotNull(launcherRound)
        org.junit.Assert.assertNotNull(appLogo)
        org.junit.Assert.assertNotNull(adaptiveBg)
        org.junit.Assert.assertNotNull(adaptiveFg)
    }
}
