package com.ims.app

import android.app.Application
import com.ims.app.data.DatabaseSeeder
import com.ims.app.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Seeds the database once on first app launch. */
class IMSApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        CoroutineScope(Dispatchers.IO).launch {
            DatabaseSeeder.seed(db)
        }
    }
}
