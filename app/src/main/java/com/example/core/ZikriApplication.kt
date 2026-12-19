package com.example.core

import android.app.Application

class ZikriApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext)
    }
}
