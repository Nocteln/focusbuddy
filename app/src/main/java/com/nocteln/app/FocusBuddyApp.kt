package com.nocteln.app

import android.util.Log
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nocteln.app.service.getForegroundApp
import com.nocteln.app.ui.navigation.AppNavHost
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first


@Composable
fun PlantFocusApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val mainApplication = context.applicationContext as MainApplication
    val blockedAppsRepository = mainApplication.blockedAppsRepository

    LaunchedEffect(Unit) {
        var currentForegroundApp: String = ""
        while (true)
        {
            val forApp: String = getForegroundApp(context) ?: ""
            if (forApp != "")
                currentForegroundApp = forApp

            val isBlocked = currentForegroundApp in blockedAppsRepository.apps.first()
            Log.d("TEST", "$currentForegroundApp = $isBlocked")
            delay(1000)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        AppNavHost(navController = navController,
            modifier = Modifier.padding(innerPadding))
    }
}