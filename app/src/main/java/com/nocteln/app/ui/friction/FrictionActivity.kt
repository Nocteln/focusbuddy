package com.nocteln.app.ui.friction

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nocteln.app.R
import com.nocteln.app.ui.AppViewModelProvider
import com.nocteln.app.ui.theme.PlantFocusTheme

const val EXTRA_BLOCKED_PACKAGE: String = "blocked_package"

class FrictionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName = appLabel(intent.getStringExtra(EXTRA_BLOCKED_PACKAGE))

        setContent {
            val viewModel: FrictionViewModel = viewModel(factory = AppViewModelProvider.Factory)

            PlantFocusTheme {
                FrictionScreen(
                    viewModel = viewModel,
                    appName = appName,
                    onContinue = { finish() },
                    onBack = {
                        startActivity(Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                        finish()
                    }
                )
            }
        }
    }

    /** Turns "com.zhiliaoapp.musically" into "TikTok". Needs the <queries> block in the manifest. */
    private fun appLabel(packageName: String?): String {
        if (packageName == null) return getString(R.string.friction_unknown_app)
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName
        }
    }
}
