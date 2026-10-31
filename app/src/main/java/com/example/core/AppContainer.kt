package com.example.core

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.repository.AiAssistantRepository
import com.example.data.repository.DhikrRepository
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context, applicationScope)
    }

    val dhikrRepository: DhikrRepository by lazy {
        DhikrRepository(database.dhikrDao(), database.progressDao())
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(context)
    }

    val aiAssistantRepository: AiAssistantRepository by lazy {
        AiAssistantRepository(dhikrRepository)
    }
}
