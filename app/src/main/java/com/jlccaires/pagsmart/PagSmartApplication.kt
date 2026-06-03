package com.jlccaires.pagsmart

import android.app.Application
import com.jlccaires.pagsmart.di.AppModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.ksp.generated.module

class PagSmartApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@PagSmartApplication)
            modules(AppModule().module)
        }
    }
}
