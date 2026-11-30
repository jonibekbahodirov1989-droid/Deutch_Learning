package com.azim.deutsch

import android.app.Application
import com.azim.deutsch.data.AppContainer

class DeutschApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
