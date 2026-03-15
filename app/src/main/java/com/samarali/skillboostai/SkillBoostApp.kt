package com.samarali.skillboostai

import android.app.Application
import com.samarali.skillboostai.di.AppContainer

class SkillBoostApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
