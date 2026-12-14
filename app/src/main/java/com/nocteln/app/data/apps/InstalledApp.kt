package com.nocteln.app.data.apps

import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_MAIN
import android.content.Intent.CATEGORY_LAUNCHER

data class InstalledApp(
    val label: String,
    val packageName: String
)

fun getLaunchableApps(context: Context): List<InstalledApp>
{
    val intent = Intent(ACTION_MAIN).addCategory(CATEGORY_LAUNCHER)

    val infos = context.packageManager.queryIntentActivities(intent, 0)

    return infos.map { info ->
        InstalledApp(
            label = info.loadLabel(context.packageManager).toString(),
            packageName = info.activityInfo.packageName
        )
    }.filter { app ->
        app.packageName != context.packageName
    }.distinctBy { app ->
        app.packageName
    }.sortedBy { app ->
        app.label.lowercase()
    }
}