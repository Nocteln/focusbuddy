package com.nocteln.app.service

import android.app.Service
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.nocteln.app.MainApplication
import com.nocteln.app.NOTIFICATION_CHANNEL_ID
import com.nocteln.app.R
import com.nocteln.app.data.apps.GraceRepository
import com.nocteln.app.data.buddy.BuddyRepository
import com.nocteln.app.data.buddy.HEALTH_LOSS_AMOUNT_WHILE_IN_APP
import com.nocteln.app.data.buddy.HEALTH_LOSS_INTERVAL_WHILE_IN_APP
import com.nocteln.app.ui.friction.EXTRA_BLOCKED_PACKAGE
import com.nocteln.app.ui.friction.FrictionActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

const val NOTIFICATION_ID = 67


class FocusService: Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var detectionJob: Job? = null


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notif = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("FocusBuddy is watching")
            .setContentText("Your buddy keeps an eye on distracting apps")
            .setOngoing(true)
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notif.build(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        )


        if (detectionJob?.isActive != true) {
            detectionJob = scope.launch {
                val mainApplication = application as MainApplication
                val blockedAppsRepository = mainApplication.blockedAppsRepository
                val graceRepository: GraceRepository = mainApplication.graceRepository
                val buddyRepository: BuddyRepository = mainApplication.buddyRepository
                var currentForegroundApp = ""
                var previousForegroundApp = ""

                val powerManager: PowerManager = getSystemService(PowerManager::class.java)

                var secInApp = 0

                while (true) {
                    val forApp: String = getForegroundApp(context = applicationContext) ?: ""
                    if (forApp != "")
                        currentForegroundApp = forApp

                    val isBlocked = currentForegroundApp in blockedAppsRepository.apps.first()
                    Log.d("TEST", "$currentForegroundApp = $isBlocked")

                    if (isBlocked && !graceRepository.isInGracePeriod() && previousForegroundApp != currentForegroundApp) {
                        startActivity(Intent(this@FocusService, FrictionActivity::class.java).apply {
                            addFlags(FLAG_ACTIVITY_NEW_TASK)
                            putExtra(EXTRA_BLOCKED_PACKAGE, currentForegroundApp)
                        })
                    }

                    if (isBlocked && powerManager.isInteractive)
                        secInApp++

                    if (secInApp >= HEALTH_LOSS_INTERVAL_WHILE_IN_APP)
                    {
                        secInApp = 0
                        buddyRepository.changeHealth(-HEALTH_LOSS_AMOUNT_WHILE_IN_APP)
                    }

                    previousForegroundApp = currentForegroundApp

                    delay(1000)
                }
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
