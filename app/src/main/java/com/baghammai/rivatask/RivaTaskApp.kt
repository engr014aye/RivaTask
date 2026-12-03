package com.baghammai.rivatask

import android.app.Application
import com.baghammai.rivatask.di.AppContainer
import com.baghammai.rivatask.di.DefaultAppContainer

class RivaTaskApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
