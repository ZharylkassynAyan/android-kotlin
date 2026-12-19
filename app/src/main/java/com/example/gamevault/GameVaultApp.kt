package com.example.gamevault

import android.app.Application
import com.example.gamevault.di.appModule
import com.example.gamevault.di.firebaseModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GameVaultApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannel(this)
        startKoin {
            androidContext(this@GameVaultApp)
            modules(firebaseModule, appModule)
        }
    }
}
