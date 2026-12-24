package com.example

import android.app.Application
import com.example.data.local.AppDatabase
import com.example.data.repository.CaptainRepository
import com.example.data.repository.FilterPreferencesRepository
import com.example.service.FeedbackNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CaptainFilterApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set

    lateinit var repository: CaptainRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        val prefs = FilterPreferencesRepository(this)
        repository = CaptainRepository(
            supportedAppDao = database.supportedAppDao(),
            orderDecisionDao = database.orderDecisionDao(),
            preferences = prefs
        )
        FeedbackNotifier.createChannel(this)
        appScope.launch {
            repository.ensureSeededApps()
        }
    }
}
