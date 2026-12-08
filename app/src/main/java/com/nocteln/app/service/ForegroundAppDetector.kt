package com.nocteln.app.service

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import kotlin.time.Duration.Companion.seconds

    fun getForegroundApp(context: Context): String? {
        val usageService = context.getSystemService(UsageStatsManager::class.java);

        val eventsQuery = usageService.queryEvents(System.currentTimeMillis()-10000, System.currentTimeMillis())

        val event: UsageEvents.Event = UsageEvents.Event()

        var packageName: String? = null

        while (eventsQuery.hasNextEvent())
        {
            eventsQuery.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED)
            {
                packageName = event.packageName
            }
        }

        return packageName
    }

