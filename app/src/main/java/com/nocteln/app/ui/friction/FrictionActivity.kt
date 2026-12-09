package com.nocteln.app.ui.friction

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nocteln.app.ui.AppViewModelProvider
import com.nocteln.app.ui.theme.PlantFocusTheme

const val EXTRA_BLOCKED_PACKAGE: String = "blocked_package"

class FrictionActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: FrictionViewModel = viewModel(factory = AppViewModelProvider.Factory)


            PlantFocusTheme() {
                FrictionScreen(
                    viewModel,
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
}