package com.nocteln.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.nocteln.app.data.apps.BlockedAppsRepository
import com.nocteln.app.data.apps.blockedAppsDataStore
import com.nocteln.app.data.buddy.BuddyRepository
import com.nocteln.app.data.buddy.buddyDataStore

const val NOTIFICATION_CHANNEL_ID = "focus_monitoring"

class MainApplication : Application() {
    lateinit var buddyRepository: BuddyRepository
    lateinit var blockedAppsRepository: BlockedAppsRepository

    override fun onCreate() {
        super.onCreate()

        buddyRepository = BuddyRepository(buddyDataStore)
        blockedAppsRepository = BlockedAppsRepository(blockedAppsDataStore)

        // notifs
        val importance = NotificationManager.IMPORTANCE_LOW
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            getString(R.string.notification_channel_monitoring_name),
            importance
        )
        channel.description = getString(R.string.notification_channel_monitoring_description)
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }
}