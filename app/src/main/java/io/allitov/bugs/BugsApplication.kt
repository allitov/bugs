package io.allitov.bugs

import android.app.Application
import io.allitov.bugs.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Точка входа приложения: запускает Koin. */
class BugsApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BugsApplication)
            modules(appModule)
        }
    }
}
