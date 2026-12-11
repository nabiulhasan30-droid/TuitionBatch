package com.tuitionbatch.app

import android.app.Application
import com.tuitionbatch.app.data.backup.CloudSyncManager
import com.tuitionbatch.app.data.local.AppDatabase
import com.tuitionbatch.app.data.local.TuitionDataSeeder
import com.tuitionbatch.app.data.repository.TuitionRepository
import com.tuitionbatch.app.notification.AlarmScheduler
import com.tuitionbatch.app.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TuitionBatchApp : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: TuitionRepository
        private set

    lateinit var cloudSyncManager: CloudSyncManager
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        // 1. Initialize Notification Channel for 15-minute reminders
        NotificationHelper.createNotificationChannel(this)

        // 2. Initialize Room Database, Repository & Cloud Sync
        database = AppDatabase.getInstance(this)
        repository = TuitionRepository(database)
        cloudSyncManager = CloudSyncManager(this, database, appScope)

        // 3. Ensure all active alarms are registered and data is seeded
        appScope.launch {
            TuitionDataSeeder.seedInitialDataIfEmpty(
                database.batchDao(),
                database.studentDao()
            )
            AlarmScheduler.rescheduleAll(this@TuitionBatchApp)
        }
    }
}
