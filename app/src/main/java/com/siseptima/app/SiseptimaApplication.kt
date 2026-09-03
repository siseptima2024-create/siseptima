package com.siseptima.app

import android.app.Application
import com.siseptima.app.data.SecureStore

class SiseptimaApplication : Application() {

    lateinit var secureStore: SecureStore
        private set

    override fun onCreate() {
        super.onCreate()
        secureStore = SecureStore.getInstance(this)
    }
}
