package com.nocteln.app.ui

import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nocteln.app.MainApplication
import com.nocteln.app.ui.home.HomeViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.nocteln.app.ui.friction.FrictionViewModel
import com.nocteln.app.ui.settings.SettingsViewModel
import com.nocteln.app.ui.settings.blockedapps.BlockedAppsViewModel

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(mainApplication().buddyRepository)
        }

        initializer {
            FrictionViewModel(mainApplication().buddyRepository, mainApplication().graceRepository)
        }

        initializer {
            SettingsViewModel(mainApplication().buddyRepository, mainApplication().blockedAppsRepository)
        }

        initializer {
            BlockedAppsViewModel(
                mainApplication().blockedAppsRepository,
                mainApplication()
            )
        }
    }
}

fun CreationExtras.mainApplication(): MainApplication = this[APPLICATION_KEY] as MainApplication