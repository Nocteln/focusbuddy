package com.nocteln.app.data.apps

import android.content.Context
import android.content.Intent
import android.content.Intent.ACTION_MAIN
import android.content.Intent.CATEGORY_LAUNCHER
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class InstalledApp(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap
)

fun getLaunchableApps(context: Context): List<InstalledApp>
{
    val intent = Intent(ACTION_MAIN).addCategory(CATEGORY_LAUNCHER)

    val infos = context.packageManager.queryIntentActivities(intent, 0)

    return infos
        .filter { info ->
            info.activityInfo.packageName != context.packageName
        }
        .distinctBy { info ->
            info.activityInfo.packageName
        }
        .map { info ->
        InstalledApp(
            label = info.loadLabel(context.packageManager).toString(),
            packageName = info.activityInfo.packageName,
            icon = info.loadIcon(context.packageManager).toBitmap(96, 96).asImageBitmap()
        )
    }   .sortedBy { app ->
        app.label.lowercase()
    }
}